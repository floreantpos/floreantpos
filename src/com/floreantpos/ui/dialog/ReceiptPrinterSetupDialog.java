package com.floreantpos.ui.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;

import org.apache.commons.lang.StringUtils;

import com.floreantpos.PosLog;
import com.floreantpos.main.Application;
import com.floreantpos.model.TerminalPrinters;
import com.floreantpos.model.VirtualPrinter;
import com.floreantpos.model.dao.TerminalPrintersDAO;
import com.floreantpos.model.dao.VirtualPrinterDAO;
import com.floreantpos.swing.PosButton;
import com.floreantpos.swing.PosUIManager;
import com.floreantpos.util.POSUtil;

import net.miginfocom.swing.MigLayout;

/**
 * Shown when something is to be printed on the receipt printer and this terminal has none. Lists the printers
 * installed on this computer; the chosen one is saved as this terminal's receipt printer, as Back Office would.
 */
public class ReceiptPrinterSetupDialog extends POSDialog {
	private static final String RECEIPT_PRINTER_NAME = "Receipt"; //$NON-NLS-1$

	private final JList<String> printerList;
	private String selectedPrinter;

	/**
	 * True when a receipt printer is set for this terminal, after asking for one if needed. False when there is none
	 * (no printers installed, or the user cancelled).
	 */
	public static boolean ensureReceiptPrinter() {
		if (StringUtils.isNotEmpty(Application.getPrinters().getReceiptPrinter())) {
			return true;
		}
		ReceiptPrinterSetupDialog dialog = new ReceiptPrinterSetupDialog(POSUtil.getFocusedWindow());
		dialog.pack();
		dialog.open();
		return !dialog.isCanceled() && StringUtils.isNotEmpty(Application.getPrinters().getReceiptPrinter());
	}

	public ReceiptPrinterSetupDialog(Window owner) {
		super(owner, "Receipt Printer"); //$NON-NLS-1$
		setResizable(false);

		Font base = UIManager.getFont("Label.font"); //$NON-NLS-1$
		JPanel content = new JPanel(new MigLayout("ins " + px(20) + ", fillx, wrap 1", "[" + px(420) + ",grow,fill]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$
		content.setBackground(Color.WHITE);

		JLabel title = new JLabel("Receipt printer is not configured"); //$NON-NLS-1$
		title.setFont(base.deriveFont(Font.BOLD, (float) PosUIManager.getFontSize(18)));
		content.add(title);

		JLabel hint = new JLabel("Select a printer. It will be saved as this terminal's receipt printer and the receipt will print."); //$NON-NLS-1$
		hint.setFont(base.deriveFont(Font.PLAIN, (float) PosUIManager.getFontSize(13)));
		hint.setForeground(new Color(0x555555));
		content.add(hint, "gapbottom " + px(8)); //$NON-NLS-1$

		DefaultListModel<String> model = new DefaultListModel<String>();
		PrintService[] services = PrintServiceLookup.lookupPrintServices(null, null);
		PrintService defaultService = PrintServiceLookup.lookupDefaultPrintService();
		int defaultIndex = -1;
		for (PrintService service : services) {
			if (defaultService != null && service.getName().equals(defaultService.getName())) {
				defaultIndex = model.size();
			}
			model.addElement(service.getName());
		}

		printerList = new JList<String>(model);
		printerList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		printerList.setFont(base.deriveFont(Font.PLAIN, (float) PosUIManager.getFontSize(15)));
		printerList.setFixedCellHeight(px(40));
		printerList.setBorder(BorderFactory.createEmptyBorder(0, px(8), 0, px(8)));
		printerList.setSelectionBackground(new Color(0xE4E4E4));
		printerList.setSelectionForeground(new Color(0x222222));
		if (defaultIndex >= 0) {
			printerList.setSelectedIndex(defaultIndex);
		}
		else if (!model.isEmpty()) {
			printerList.setSelectedIndex(0);
		}
		printerList.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 2) {
					doSave();
				}
			}
		});

		JScrollPane scroll = new JScrollPane(printerList);
		scroll.setBorder(BorderFactory.createLineBorder(new Color(0xDADADA)));
		content.add(scroll, "h " + px(Math.min(6, Math.max(3, model.size())) * 40 + 4) + "!"); //$NON-NLS-1$ //$NON-NLS-2$

		if (model.isEmpty()) {
			JLabel none = new JLabel("No printers are installed on this computer."); //$NON-NLS-1$
			none.setForeground(new Color(0xC62828));
			content.add(none);
		}

		PosButton btnCancel = new PosButton("CANCEL"); //$NON-NLS-1$
		btnCancel.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				setCanceled(true);
				dispose();
			}
		});
		PosButton btnSave = new PosButton("SAVE & PRINT"); //$NON-NLS-1$
		btnSave.setEnabled(!model.isEmpty());
		btnSave.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				doSave();
			}
		});
		JPanel buttons = new JPanel(new MigLayout("ins 0, fillx", "[grow][" + px(120) + "!][" + px(150) + "!]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		buttons.setOpaque(false);
		buttons.add(btnCancel, "cell 1 0, h " + px(48) + "!"); //$NON-NLS-1$ //$NON-NLS-2$
		buttons.add(btnSave, "cell 2 0, h " + px(48) + "!"); //$NON-NLS-1$ //$NON-NLS-2$
		content.add(buttons, "gaptop " + px(12)); //$NON-NLS-1$

		getContentPane().setLayout(new BorderLayout());
		getContentPane().add(content, BorderLayout.CENTER);
	}

	private static int px(int size) {
		return PosUIManager.getSize(size);
	}

	private void doSave() {
		String printerName = printerList.getSelectedValue();
		if (printerName == null) {
			return;
		}
		try {
			saveReceiptPrinter(printerName);
			selectedPrinter = printerName;
			setCanceled(false);
			dispose();
		} catch (Exception e) {
			PosLog.error(getClass(), e);
			POSMessageDialog.showError(this, "Could not save the receipt printer: " + e.getMessage()); //$NON-NLS-1$
		}
	}

	/** Same records Back Office writes: a receipt-type virtual printer, mapped to a device for this terminal. */
	private static void saveReceiptPrinter(String printerName) {
		VirtualPrinter receipt = null;
		List<VirtualPrinter> virtualPrinters = VirtualPrinterDAO.getInstance().findAll();
		if (virtualPrinters != null) {
			for (VirtualPrinter vp : virtualPrinters) {
				if (vp.getType() != null && vp.getType() == VirtualPrinter.RECEIPT) {
					receipt = vp;
					break;
				}
			}
		}
		if (receipt == null) {
			receipt = VirtualPrinterDAO.getInstance().findPrinterByName(RECEIPT_PRINTER_NAME);
		}
		if (receipt == null) {
			receipt = new VirtualPrinter();
			receipt.setName(RECEIPT_PRINTER_NAME);
			receipt.setEnabled(true);
		}
		receipt.setType(VirtualPrinter.RECEIPT);
		VirtualPrinterDAO.getInstance().saveOrUpdate(receipt);

		TerminalPrinters terminalPrinter = TerminalPrintersDAO.getInstance().findPrinters(receipt);
		if (terminalPrinter == null) {
			terminalPrinter = new TerminalPrinters();
		}
		terminalPrinter.setTerminal(Application.getInstance().getTerminal());
		terminalPrinter.setVirtualPrinter(receipt);
		terminalPrinter.setPrinterName(printerName);
		TerminalPrintersDAO.getInstance().saveOrUpdate(terminalPrinter);

		Application.getPrinters().setReceiptPrinter(printerName);
	}

	public String getSelectedPrinter() {
		return selectedPrinter;
	}
}
