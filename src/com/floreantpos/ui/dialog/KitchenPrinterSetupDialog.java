package com.floreantpos.ui.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.UIManager;

import com.floreantpos.PosLog;
import com.floreantpos.main.Application;
import com.floreantpos.model.PosPrinters;
import com.floreantpos.model.PrinterGroup;
import com.floreantpos.model.TerminalPrinters;
import com.floreantpos.model.VirtualPrinter;
import com.floreantpos.model.dao.PrinterGroupDAO;
import com.floreantpos.model.dao.TerminalPrintersDAO;
import com.floreantpos.model.dao.VirtualPrinterDAO;
import com.floreantpos.swing.PosButton;
import com.floreantpos.swing.PosUIManager;
import com.floreantpos.util.POSUtil;

import net.miginfocom.swing.MigLayout;

/**
 * Shown on Send to Kitchen when this terminal has no kitchen printer. The ticked printers on this computer are saved
 * as kitchen printers, the same records Back Office writes, and put in a new default printer group (KitchenPrinters001,
 * 002, ...) so every item without its own group prints on all of them.
 */
public class KitchenPrinterSetupDialog extends POSDialog {
	private static boolean declinedThisSession;

	private final List<JCheckBox> boxes = new ArrayList<JCheckBox>();
	private final PosButton btnSave;

	/**
	 * True when kitchen printers are available (or a kitchen display is set up), after asking for printers if needed.
	 * After a Cancel it does not ask again until the POS is restarted.
	 */
	public static boolean ensureKitchenPrinters() {
		return ensureKitchenPrinters(false);
	}

	/** @param askEvenIfDeclined ask again even after a Cancel earlier in this session (an explicit Send press). */
	public static boolean ensureKitchenPrinters(boolean askEvenIfDeclined) {
		try {
			PosPrinters printers = PosPrinters.load();
			if (printers != null && printers.getKitchenPrinters() != null && !printers.getKitchenPrinters().isEmpty()) {
				return true;
			}
			List<VirtualPrinter> all = VirtualPrinterDAO.getInstance().findAll();
			if (all != null) {
				for (VirtualPrinter vp : all) {
					if (vp.getType() != null && vp.getType() == VirtualPrinter.KITCHEN_DISPLAY) {
						return true;
					}
				}
			}
		} catch (Exception e) {
			PosLog.error(KitchenPrinterSetupDialog.class, e);
			return false;
		}
		if (declinedThisSession && !askEvenIfDeclined) {
			return false;
		}
		KitchenPrinterSetupDialog dialog = new KitchenPrinterSetupDialog(POSUtil.getFocusedWindow());
		dialog.pack();
		dialog.open();
		if (dialog.isCanceled()) {
			declinedThisSession = true;
			return false;
		}
		return true;
	}

	public KitchenPrinterSetupDialog(Window owner) {
		super(owner, "Kitchen Printers"); //$NON-NLS-1$
		setResizable(false);

		Font base = UIManager.getFont("Label.font"); //$NON-NLS-1$
		JPanel content = new JPanel(new MigLayout("ins " + px(20) + ", fillx, wrap 1", "[" + px(440) + ",grow,fill]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$
		content.setBackground(Color.WHITE);

		JLabel title = new JLabel("Kitchen printer is not configured"); //$NON-NLS-1$
		title.setFont(base.deriveFont(Font.BOLD, (float) PosUIManager.getFontSize(18)));
		content.add(title);

		JLabel hint = new JLabel("<html>Tick the printers the kitchen order should print on. They are saved as kitchen printers in a new printer group, then the order prints.</html>"); //$NON-NLS-1$
		hint.setFont(base.deriveFont(Font.PLAIN, (float) PosUIManager.getFontSize(13)));
		hint.setForeground(new Color(0x555555));
		content.add(hint, "w " + px(440) + "!, gapbottom " + px(8)); //$NON-NLS-1$ //$NON-NLS-2$

		JPanel list = new JPanel(new MigLayout("ins 0, gap 0, fillx, wrap 1", "[grow,fill]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		list.setBackground(Color.WHITE);
		PrintService[] services = PrintServiceLookup.lookupPrintServices(null, null);
		PrintService defaultService = PrintServiceLookup.lookupDefaultPrintService();
		for (PrintService service : services) {
			JCheckBox box = new JCheckBox(service.getName());
			box.setFont(base.deriveFont(Font.PLAIN, (float) PosUIManager.getFontSize(15)));
			box.setBackground(Color.WHITE);
			box.setFocusable(false);
			box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			box.setIconTextGap(px(10));
			box.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(boxes.isEmpty() ? 0 : 1, 0, 0, 0, new Color(0xEAEAEA)),
					BorderFactory.createEmptyBorder(0, px(10), 0, px(10))));
			if (defaultService != null && service.getName().equals(defaultService.getName())) {
				box.setSelected(true);
			}
			box.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					updateSaveButton();
				}
			});
			boxes.add(box);
			list.add(box, "h " + px(44) + "!"); //$NON-NLS-1$ //$NON-NLS-2$
		}

		JScrollPane scroll = new JScrollPane(list);
		scroll.setBorder(BorderFactory.createLineBorder(new Color(0xDADADA)));
		scroll.getVerticalScrollBar().setUnitIncrement(px(16));
		content.add(scroll, "h " + px(Math.min(6, Math.max(3, boxes.size())) * 44 + 4) + "!"); //$NON-NLS-1$ //$NON-NLS-2$

		if (boxes.isEmpty()) {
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
		btnSave = new PosButton("SAVE & PRINT"); //$NON-NLS-1$
		btnSave.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				doSave();
			}
		});
		updateSaveButton();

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

	private void updateSaveButton() {
		boolean any = false;
		for (JCheckBox box : boxes) {
			any |= box.isSelected();
		}
		btnSave.setEnabled(any);
	}

	private void doSave() {
		List<String> devices = new ArrayList<String>();
		for (JCheckBox box : boxes) {
			if (box.isSelected()) {
				devices.add(box.getText());
			}
		}
		if (devices.isEmpty()) {
			return;
		}
		try {
			saveKitchenPrinters(devices);
			setCanceled(false);
			dispose();
		} catch (Exception e) {
			PosLog.error(getClass(), e);
			POSMessageDialog.showError(this, "Could not save the kitchen printers: " + e.getMessage()); //$NON-NLS-1$
		}
	}

	/**
	 * Maps each device to a kitchen virtual printer for this terminal (reusing kitchen printers that have no device on
	 * this terminal yet, else creating "Kitchen N"), then saves a new default group with all of them.
	 */
	private static void saveKitchenPrinters(List<String> devices) {
		List<VirtualPrinter> all = VirtualPrinterDAO.getInstance().findAll();
		Set<String> usedNames = new HashSet<String>();
		List<VirtualPrinter> unmapped = new ArrayList<VirtualPrinter>();
		if (all != null) {
			for (VirtualPrinter vp : all) {
				usedNames.add(vp.getName());
				if (vp.getType() != null && vp.getType() == VirtualPrinter.KITCHEN && TerminalPrintersDAO.getInstance().findPrinters(vp) == null) {
					unmapped.add(vp);
				}
			}
		}

		List<String> groupPrinterNames = new ArrayList<String>();
		int next = 1;
		for (String device : devices) {
			VirtualPrinter vp;
			if (!unmapped.isEmpty()) {
				vp = unmapped.remove(0);
			}
			else {
				while (usedNames.contains("Kitchen " + next)) { //$NON-NLS-1$
					next++;
				}
				vp = new VirtualPrinter();
				vp.setName("Kitchen " + next); //$NON-NLS-1$
				usedNames.add(vp.getName());
				vp.setType(VirtualPrinter.KITCHEN);
			}
			vp.setEnabled(true);
			VirtualPrinterDAO.getInstance().saveOrUpdate(vp);

			TerminalPrinters terminalPrinter = new TerminalPrinters();
			terminalPrinter.setTerminal(Application.getInstance().getTerminal());
			terminalPrinter.setVirtualPrinter(vp);
			terminalPrinter.setPrinterName(device);
			TerminalPrintersDAO.getInstance().saveOrUpdate(terminalPrinter);

			groupPrinterNames.add(vp.getName());
		}

		List<PrinterGroup> groups = PrinterGroupDAO.getInstance().findAll();
		Set<String> groupNames = new HashSet<String>();
		if (groups != null) {
			for (PrinterGroup group : groups) {
				groupNames.add(group.getName());
				if (group.isIsDefault()) {
					group.setIsDefault(false);
					PrinterGroupDAO.getInstance().saveOrUpdate(group);
				}
			}
		}
		int number = 1;
		while (groupNames.contains(String.format("KitchenPrinters%03d", number))) { //$NON-NLS-1$
			number++;
		}
		PrinterGroup group = new PrinterGroup();
		group.setName(String.format("KitchenPrinters%03d", number)); //$NON-NLS-1$
		group.setPrinterNames(groupPrinterNames);
		group.setIsDefault(true);
		PrinterGroupDAO.getInstance().saveOrUpdate(group);

		PosPrinters.load(); // refreshes the shared kitchen printer list
	}
}
