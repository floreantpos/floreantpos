/**
 * ************************************************************************
 * * The contents of this file are subject to the MRPL 1.2
 * * (the  "License"),  being   the  Mozilla   Public  License
 * * Version 1.1  with a permitted attribution clause; you may not  use this
 * * file except in compliance with the License. You  may  obtain  a copy of
 * * the License at http://www.floreantpos.org/license.html
 * * Software distributed under the License  is  distributed  on  an "AS IS"
 * * basis, WITHOUT WARRANTY OF ANY KIND, either express or implied. See the
 * * License for the specific  language  governing  rights  and  limitations
 * * under the License.
 * * The Original Code is FLOREANT POS.
 * * The Initial Developer of the Original Code is OROCUBE LLC
 * * All portions are Copyright (C) 2015 OROCUBE LLC
 * * All Rights Reserved.
 * ************************************************************************
 */
package com.floreantpos.ui.views.payment;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.floreantpos.Messages;
import com.floreantpos.main.Application;
import com.floreantpos.model.OrderType;
import com.floreantpos.model.PosTransaction;
import com.floreantpos.model.Restaurant;
import com.floreantpos.model.Ticket;
import com.floreantpos.model.User;
import com.floreantpos.model.dao.TicketDAO;
import com.floreantpos.report.ReceiptPrintService;
import com.floreantpos.swing.PosScrollPane;
import com.floreantpos.swing.PosUIManager;
import com.floreantpos.ui.RefreshableView;
import com.floreantpos.ui.dialog.NumberSelectionDialog2;
import com.floreantpos.ui.dialog.POSDialog;
import com.floreantpos.ui.dialog.POSMessageDialog;
import com.floreantpos.ui.ticket.TicketViewerTable;
import com.floreantpos.ui.ticket.TicketViewerTableChangeListener;
import com.floreantpos.ui.ticket.TicketViewerTableModel;
import com.floreantpos.model.TicketItem;
import com.floreantpos.ui.views.order.OrderController;
import com.floreantpos.ui.views.order.OrderView;
import com.floreantpos.util.CurrencyUtil;
import com.floreantpos.util.NumberUtil;
import com.floreantpos.util.POSUtil;

import net.miginfocom.swing.MigLayout;

//TODO: REVISE CODE
public class SettleTicketDialog extends POSDialog implements PaymentListener, TicketViewerTableChangeListener, RefreshableView {
	public static final String LOYALTY_DISCOUNT_PERCENTAGE = "loyalty_discount_percentage"; //$NON-NLS-1$
	public static final String LOYALTY_POINT = "loyalty_point"; //$NON-NLS-1$
	public static final String LOYALTY_COUPON = "loyalty_coupon"; //$NON-NLS-1$
	public static final String LOYALTY_DISCOUNT = "loyalty_discount"; //$NON-NLS-1$
	public static final String LOYALTY_ID = "loyalty_id"; //$NON-NLS-1$

	private PaymentView paymentView;
	private TicketViewerTable ticketViewerTable;
	private javax.swing.JScrollPane ticketScrollPane;
	private Ticket ticket;
	private JTextField tfSubtotal;
	private JTextField tfDiscount;
	private JTextField tfDeliveryCharge;
	private JTextField tfTax;
	private JTextField tfTotal;
	private JTextField tfGratuity;
	private JTextField tfPaid;
	private JTextField tfDue;
	private SettleTicketProcessor ticketProcessor = null;

	public SettleTicketDialog(Ticket ticket) {
		this(ticket, Application.getCurrentUser());
	}

	public SettleTicketDialog(Ticket ticket, User currentUser) {
		super();
		this.ticket = ticket;
		ticketProcessor = new SettleTicketProcessor(currentUser, this);
		if (ticket.getOrderType().isConsolidateItemsInReceipt()) {
			ticket.consolidateTicketItems();
		}

		setTitle(Messages.getString("SettleTicketDialog.6")); //$NON-NLS-1$
		getContentPane().setLayout(new BorderLayout());

		JPanel centerPanel = new JPanel(new BorderLayout(px(6), px(6)));
		centerPanel.setBorder(BorderFactory.createEmptyBorder(px(12), px(12), px(12), 0));

		ticketViewerTable = new TicketViewerTable(ticket) {
			@Override
			public TableCellRenderer getCellRenderer(int row, int column) {
				return settleRenderer != null ? settleRenderer : super.getCellRenderer(row, column);
			}

			@Override
			protected void paintComponent(java.awt.Graphics g) {
				super.paintComponent(g);
				paintSeatRowsAndColumnLines(this, g);
			}
		};
		styleTicketTable();
		((TicketViewerTableModel) ticketViewerTable.getModel()).setGroupBySeat(true);
		ticketScrollPane = new PosScrollPane(ticketViewerTable);
		ticketScrollPane.setBorder(BorderFactory.createLineBorder(GRID));
		ticketScrollPane.getViewport().setBackground(Color.WHITE);

		centerPanel.add(createTicketInfoPanel(), BorderLayout.NORTH);
		centerPanel.add(ticketScrollPane, BorderLayout.CENTER);
		centerPanel.add(createTotalViewerPanel(), BorderLayout.SOUTH);

		paymentView = new PaymentView(ticketProcessor, this);
		paymentView.setBorder(BorderFactory.createEmptyBorder(px(12), px(6), px(12), px(12)));

		getContentPane().add(centerPanel, BorderLayout.CENTER);
		getContentPane().add(paymentView, BorderLayout.EAST);

		// The payment side takes a share of the width, so it grows on large screens and still fits 1024x768.
		addComponentListener(new ComponentAdapter() {
			@Override
			public void componentResized(ComponentEvent e) {
				fitPaymentWidth();
			}

			@Override
			public void componentShown(ComponentEvent e) {
				fitPaymentWidth();
			}
		});

		this.ticketProcessor.addPaymentListener(this);

		paymentView.setTicket(ticket);
		ticketProcessor.setTicket(ticket);
		paymentView.updateView();
		paymentView.setDefaultFocus();
		updateView();
	}

	private static final Color GRID = new Color(0xDADADA);
	private static final Color HEADER_BG = new Color(0xF3F3F3);
	private static final Color ZEBRA = new Color(0xF9F9F9);
	private static final Color TEXT = new Color(0x222222);

	private final TableCellRenderer settleRenderer = new SettleCellRenderer();

	private static int px(int size) {
		return PosUIManager.getSize(size);
	}

	private void fitPaymentWidth() {
		int w = getContentPane().getWidth();
		if (w <= 0) {
			return;
		}
		int share = (int) (w * 0.42);
		int width = Math.max(share, Math.min(px(440), w / 2));
		Dimension current = paymentView.getPreferredSize();
		if (paymentView.isPreferredSizeSet() && current.width == width) {
			return;
		}
		paymentView.setPreferredSize(new Dimension(width, 10));
		getContentPane().revalidate();
		getContentPane().repaint();
	}

	/** Compact rows, clear grid lines and a plain header for the ticket items. */
	private void styleTicketTable() {
		JTable table = ticketViewerTable;
		table.setShowGrid(true);
		table.setShowHorizontalLines(true);
		table.setShowVerticalLines(false); // drawn in paintSeatRowsAndColumnLines, skipped on seat rows
		table.setGridColor(GRID);
		table.setIntercellSpacing(new Dimension(1, 1));
		table.setBackground(Color.WHITE);
		table.setSelectionBackground(new Color(0xE4E4E4));
		table.setSelectionForeground(TEXT);
		table.setFont(table.getFont().deriveFont(Font.PLAIN, (float) PosUIManager.getFontSize(16)));
		table.setRowHeight(px(44));

		setFixedWidth(table.getColumnModel().getColumn(0), px(64));
		setFixedWidth(table.getColumnModel().getColumn(2), px(96));

		JTableHeader header = table.getTableHeader();
		header.setReorderingAllowed(false);
		header.setResizingAllowed(false);
		header.setPreferredSize(new Dimension(10, px(32)));
		header.setDefaultRenderer(new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
				super.getTableCellRendererComponent(t, value, false, false, row, column);
				setFont(t.getFont().deriveFont(Font.BOLD, (float) PosUIManager.getFontSize(13)));
				setForeground(new Color(0x555555));
				setBackground(HEADER_BG);
				setOpaque(true);
				setHorizontalAlignment(column == 0 ? CENTER : column == 1 ? LEFT : RIGHT);
				setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, column < 2 ? 1 : 0, GRID),
						BorderFactory.createEmptyBorder(0, px(10), 0, px(10))));
				return this;
			}
		});
	}

	private static final Color SEAT_BG = new Color(0xEDEDED);
	private static final Color SEAT_ACCENT = new Color(0xF57C00);

	private static boolean isSeatRow(JTable table, int row) {
		Object item = ((TicketViewerTableModel) table.getModel()).get(row);
		return item instanceof TicketItem && ((TicketItem) item).isTreatAsSeat();
	}

	/**
	 * Column lines for item rows, and seat rows drawn as one merged band: no column lines, a tinted background, an
	 * accent bar and the seat name starting in the quantity column.
	 */
	private void paintSeatRowsAndColumnLines(JTable table, java.awt.Graphics g) {
		java.awt.Rectangle clip = g.getClipBounds();
		if (clip == null || table.getRowCount() == 0) {
			return;
		}
		int first = table.rowAtPoint(new java.awt.Point(0, clip.y));
		int last = table.rowAtPoint(new java.awt.Point(0, clip.y + clip.height - 1));
		if (first < 0) {
			first = 0;
		}
		if (last < 0) {
			last = table.getRowCount() - 1;
		}
		java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
		g2.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING, java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		int columns = table.getColumnCount();
		for (int row = first; row <= last; row++) {
			java.awt.Rectangle r = table.getCellRect(row, 0, true);
			if (isSeatRow(table, row)) {
				Object item = ((TicketViewerTableModel) table.getModel()).get(row);
				g2.setColor(SEAT_BG);
				g2.fillRect(0, r.y, table.getWidth(), r.height - 1);
				g2.setColor(SEAT_ACCENT);
				g2.fillRect(0, r.y, px(4), r.height - 1);
				g2.setFont(table.getFont().deriveFont(Font.BOLD));
				g2.setColor(TEXT);
				java.awt.FontMetrics fm = g2.getFontMetrics();
				String text = ((TicketItem) item).getName().toUpperCase();
				g2.drawString(text, px(12), r.y + (r.height - fm.getHeight()) / 2 + fm.getAscent());
				continue;
			}
			g2.setColor(GRID);
			for (int c = 0; c < columns - 1; c++) {
				java.awt.Rectangle cell = table.getCellRect(row, c, true);
				int x = cell.x + cell.width - 1;
				g2.drawLine(x, r.y, x, r.y + r.height - 1);
			}
		}
		g2.dispose();
	}

	private static void styleAmountField(JTextField field, Font font) {
		field.setFont(font);
		field.setEditable(false);
		field.setFocusable(false);
		field.setHorizontalAlignment(SwingConstants.TRAILING);
		field.setForeground(TEXT);
		field.setBackground(Color.WHITE);
		field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(GRID), BorderFactory.createEmptyBorder(px(3), px(8), px(3), px(8))));
	}

	private static void setFixedWidth(TableColumn column, int width) {
		column.setMinWidth(width);
		column.setMaxWidth(width);
		column.setPreferredWidth(width);
	}

	/** One line per cell: quantity centred, item left, price right, light zebra rows. */
	private class SettleCellRenderer extends DefaultTableCellRenderer {
		@Override
		public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
			super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
			if (isSeatRow(table, row)) {
				setText(""); //$NON-NLS-1$
				setToolTipText(null);
				setBackground(SEAT_BG);
				return this;
			}
			String text = ""; //$NON-NLS-1$
			if (value instanceof Double || value instanceof Float) {
				text = NumberUtil.formatNumber(((Number) value).doubleValue());
			}
			else if (value != null) {
				text = value.toString();
			}
			setText(text);
			setToolTipText(column == 1 && !text.isEmpty() ? text : null);
			setHorizontalAlignment(column == 0 ? CENTER : column == 1 ? LEFT : RIGHT);
			setBorder(BorderFactory.createEmptyBorder(0, px(10), 0, px(10)));
			if (!isSelected) {
				setBackground(row % 2 == 0 ? Color.WHITE : ZEBRA);
				setForeground(TEXT);
			}
			return this;
		}
	}

	public void updateView() {
		if (ticket == null) {
			tfSubtotal.setText(""); //$NON-NLS-1$
			tfDiscount.setText(""); //$NON-NLS-1$
			tfDeliveryCharge.setText(""); //$NON-NLS-1$
			tfTax.setText(""); //$NON-NLS-1$
			tfTotal.setText(""); //$NON-NLS-1$
			tfGratuity.setText(""); //$NON-NLS-1$
			tfPaid.setText(""); //$NON-NLS-1$
			tfDue.setText(""); //$NON-NLS-1$
			return;
		}
		tfSubtotal.setText(NumberUtil.formatNumber(ticket.getSubtotalAmount()));
		tfDiscount.setText(NumberUtil.formatNumber(ticket.getDiscountAmount()));
		tfDeliveryCharge.setText(NumberUtil.formatNumber(ticket.getDeliveryCharge()));

		if (Application.getInstance().isPriceIncludesTax()) {
			tfTax.setText(Messages.getString("TicketView.35")); //$NON-NLS-1$
		}
		else {
			tfTax.setText(NumberUtil.formatNumber(ticket.getTaxAmount()));
		}
		if (ticket.getGratuity() != null) {
			tfGratuity.setText(NumberUtil.formatNumber(ticket.getGratuity().getAmount()));
		}
		else {
			tfGratuity.setText("0.00"); //$NON-NLS-1$
		}
		tfTotal.setText(NumberUtil.formatNumber(ticket.getTotalAmount()));
		tfPaid.setText(NumberUtil.formatNumber(ticket.getPaidAmount()));
		tfDue.setText(NumberUtil.formatNumber(ticket.getDueAmount()));
		Double due = ticket.getDueAmount();
		tfDue.setForeground(due != null && due > 0.001 ? new Color(0xC62828) : TEXT);
	}

	private JPanel createTicketInfoPanel() {

		JLabel lblTicket = new javax.swing.JLabel();
		lblTicket.setText(Messages.getString("SettleTicketDialog.0")); //$NON-NLS-1$

		JLabel labelTicketNumber = new JLabel();
		labelTicketNumber.setText("[" + String.valueOf(ticket.getId()) + "]"); //$NON-NLS-1$ //$NON-NLS-2$

		JLabel lblTable = new javax.swing.JLabel();
		lblTable.setText(", " + Messages.getString("SettleTicketDialog.3")); //$NON-NLS-1$ //$NON-NLS-2$

		JLabel labelTableNumber = new JLabel();
		labelTableNumber.setText("[" + getTableNumbers(ticket.getTableNumbers()) + "]"); //$NON-NLS-1$ //$NON-NLS-2$

		if (ticket.getTableNumbers().isEmpty()) {
			labelTableNumber.setVisible(false);
			lblTable.setVisible(false);
		}

		JLabel lblCustomer = new javax.swing.JLabel();
		lblCustomer.setText(", " + Messages.getString("SettleTicketDialog.10") + ": "); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$

		JLabel labelCustomer = new JLabel();
		labelCustomer.setText(ticket.getProperty(Ticket.CUSTOMER_NAME));

		if (ticket.getProperty(Ticket.CUSTOMER_NAME) == null) {
			labelCustomer.setVisible(false);
			lblCustomer.setVisible(false);
		}

		JPanel ticketInfoPanel = new com.floreantpos.swing.TransparentPanel(new MigLayout("hidemode 3,insets 0", "[]0[]0[]0[]0[]0[]", "[]")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$

		ticketInfoPanel.add(lblTicket);
		ticketInfoPanel.add(labelTicketNumber);
		ticketInfoPanel.add(lblTable);
		ticketInfoPanel.add(labelTableNumber);
		ticketInfoPanel.add(lblCustomer);
		ticketInfoPanel.add(labelCustomer);

		Font infoFont = lblTicket.getFont().deriveFont(Font.BOLD, (float) PosUIManager.getFontSize(14));
		for (Component c : ticketInfoPanel.getComponents()) {
			c.setFont(infoFont);
			c.setForeground(TEXT);
		}

		return ticketInfoPanel;
	}

	private String getTableNumbers(List<Integer> numbers) {

		String tableNumbers = ""; //$NON-NLS-1$

		for (Iterator iterator = numbers.iterator(); iterator.hasNext();) {
			Integer n = (Integer) iterator.next();
			tableNumbers += n;

			if (iterator.hasNext()) {
				tableNumbers += ", "; //$NON-NLS-1$
			}
		}
		return tableNumbers;
	}

	//	public boolean hasMyKalaId() {
	//		if (ticket == null)
	//			return false;
	//
	//		if (ticket.hasProperty(LOYALTY_ID)) {
	//			return true;
	//		}
	//
	//		return false;
	//	}
	//
	//	public void submitMyKalaDiscount() {
	//		if (ticket.hasProperty(LOYALTY_ID)) {
	//			POSMessageDialog.showError(Application.getPosWindow(), Messages.getString("SettleTicketDialog.18")); //$NON-NLS-1$
	//			return;
	//		}
	//
	//		try {
	//			String loyaltyid = JOptionPane.showInputDialog(Messages.getString("SettleTicketDialog.19")); //$NON-NLS-1$
	//
	//			if (StringUtils.isEmpty(loyaltyid)) {
	//				return;
	//			}
	//
	//			ticket.addProperty(LOYALTY_ID, loyaltyid);
	//
	//			String transactionURL = buildLoyaltyApiURL(ticket, loyaltyid);
	//
	//			String string = IOUtils.toString(new URL(transactionURL).openStream());
	//
	//			JsonReader reader = Json.createReader(new StringReader(string));
	//			JsonObject object = reader.readObject();
	//			JsonArray jsonArray = (JsonArray) object.get("discounts"); //$NON-NLS-1$
	//			for (int i = 0; i < jsonArray.size(); i++) {
	//				JsonObject jsonObject = (JsonObject) jsonArray.get(i);
	//				addCoupon(ticket, jsonObject);
	//			}
	//
	//			updateModel();
	//
	//			OrderController.saveOrder(ticket);
	//
	//			POSMessageDialog.showMessage(Application.getPosWindow(), Messages.getString("SettleTicketDialog.21")); //$NON-NLS-1$
	//			paymentView.updateView();
	//		} catch (Exception e) {
	//			POSMessageDialog.showError(Application.getPosWindow(), Messages.getString("SettleTicketDialog.22"), e); //$NON-NLS-1$
	//		}
	//	}

	public String buildLoyaltyApiURL(Ticket ticket, String loyaltyid) {
		Restaurant restaurant = Application.getInstance().getRestaurant();

		String transactionURL = "http://cloud.floreantpos.org/tri2/kala_api?"; //$NON-NLS-1$
		transactionURL += "kala_id=" + loyaltyid; //$NON-NLS-1$
		transactionURL += "&store_id=" + restaurant.getUniqueId(); //$NON-NLS-1$
		transactionURL += "&store_name=" + POSUtil.encodeURLString(restaurant.getName()); //$NON-NLS-1$
		transactionURL += "&store_zip=" + restaurant.getZipCode(); //$NON-NLS-1$
		transactionURL += "&terminal=" + ticket.getTerminal().getId(); //$NON-NLS-1$
		transactionURL += "&server=" + POSUtil.encodeURLString(ticket.getOwner().getFirstName() + " " + ticket.getOwner().getLastName()); //$NON-NLS-1$ //$NON-NLS-2$
		transactionURL += "&" + ticket.toURLForm(); //$NON-NLS-1$

		return transactionURL;
	}

	private JPanel createTotalViewerPanel() {

		JLabel lblSubtotal = new javax.swing.JLabel();
		lblSubtotal.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
		lblSubtotal.setText(com.floreantpos.POSConstants.SUBTOTAL + ":" + " " + CurrencyUtil.getCurrencySymbol()); //$NON-NLS-1$ //$NON-NLS-2$

		tfSubtotal = new javax.swing.JTextField(10);
		tfSubtotal.setHorizontalAlignment(SwingConstants.TRAILING);
		tfSubtotal.setEditable(false);

		JLabel lblDiscount = new javax.swing.JLabel();
		lblDiscount.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
		lblDiscount.setText(Messages.getString("TicketView.9") + " " + CurrencyUtil.getCurrencySymbol()); //$NON-NLS-1$ //$NON-NLS-2$

		tfDiscount = new javax.swing.JTextField(10);
		// tfDiscount.setFont(tfDiscount.getFont().deriveFont(Font.PLAIN, 16));
		tfDiscount.setHorizontalAlignment(SwingConstants.TRAILING);
		tfDiscount.setEditable(false);
		tfDiscount.setText(ticket.getDiscountAmount().toString());

		JLabel lblDeliveryCharge = new javax.swing.JLabel();
		lblDeliveryCharge.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
		lblDeliveryCharge.setText("Delivery Charge:" + " " + CurrencyUtil.getCurrencySymbol()); //$NON-NLS-1$ //$NON-NLS-2$

		tfDeliveryCharge = new javax.swing.JTextField(10);
		tfDeliveryCharge.setHorizontalAlignment(SwingConstants.TRAILING);
		tfDeliveryCharge.setEditable(false);

		JLabel lblTax = new javax.swing.JLabel();
		lblTax.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
		lblTax.setText(com.floreantpos.POSConstants.TAX + ":" + " " + CurrencyUtil.getCurrencySymbol()); //$NON-NLS-1$ //$NON-NLS-2$

		tfTax = new javax.swing.JTextField(10);
		// tfTax.setFont(tfTax.getFont().deriveFont(Font.PLAIN, 16));
		tfTax.setEditable(false);
		tfTax.setHorizontalAlignment(SwingConstants.TRAILING);

		JLabel lblGratuity = new javax.swing.JLabel();
		lblGratuity.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
		lblGratuity.setText(Messages.getString("SettleTicketDialog.5") + ":" + " " + CurrencyUtil.getCurrencySymbol()); //$NON-NLS-1$//$NON-NLS-2$ //$NON-NLS-3$

		tfGratuity = new javax.swing.JTextField(10);
		tfGratuity.setEditable(false);
		tfGratuity.setHorizontalAlignment(SwingConstants.TRAILING);

		JLabel lblTotal = new javax.swing.JLabel();
		lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, PosUIManager.getFontSize(18)));
		lblTotal.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
		lblTotal.setText(com.floreantpos.POSConstants.TOTAL + ":" + " " + CurrencyUtil.getCurrencySymbol()); //$NON-NLS-1$ //$NON-NLS-2$

		tfTotal = new javax.swing.JTextField(10);
		tfTotal.setFont(tfTotal.getFont().deriveFont(Font.BOLD, PosUIManager.getFontSize(18)));
		tfTotal.setHorizontalAlignment(SwingConstants.TRAILING);
		tfTotal.setEditable(false);

		JLabel lblPaid = new JLabel("Paid: " + CurrencyUtil.getCurrencySymbol()); //$NON-NLS-1$
		tfPaid = new JTextField(10);
		JLabel lblDue = new JLabel("Due: " + CurrencyUtil.getCurrencySymbol()); //$NON-NLS-1$
		tfDue = new JTextField(10);

		// Two columns: the breakdown on the left, Total / Paid / Due on the right.
		Font small = lblSubtotal.getFont().deriveFont(Font.PLAIN, (float) PosUIManager.getFontSize(14));
		Font big = lblSubtotal.getFont().deriveFont(Font.BOLD, (float) PosUIManager.getFontSize(18));
		JLabel[] smallLabels = { lblSubtotal, lblDiscount, lblTax, lblDeliveryCharge, lblGratuity, lblPaid };
		JTextField[] smallFields = { tfSubtotal, tfDiscount, tfTax, tfDeliveryCharge, tfGratuity, tfPaid };
		for (JLabel l : smallLabels) {
			l.setFont(small);
			l.setForeground(new Color(0x555555));
			l.setHorizontalAlignment(SwingConstants.RIGHT);
		}
		for (JTextField f : smallFields) {
			styleAmountField(f, small);
		}
		lblTotal.setFont(big);
		lblDue.setFont(big);
		lblTotal.setForeground(TEXT);
		lblDue.setForeground(TEXT);
		lblDue.setHorizontalAlignment(SwingConstants.RIGHT);
		styleAmountField(tfTotal, big);
		styleAmountField(tfDue, big);

		JPanel ticketAmountPanel = new com.floreantpos.swing.TransparentPanel(new MigLayout("hidemode 3,ins " + px(6) + " 0 0 0,fillx", //$NON-NLS-1$ //$NON-NLS-2$
				"[right][grow,fill]" + px(28) + "[right][grow,fill]", "[]" + px(2) + "[]" + px(2) + "[]" + px(2) + "[]")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$ //$NON-NLS-5$ //$NON-NLS-6$
		boolean delivery = ticket.getOrderType().isDelivery() && !ticket.isCustomerWillPickup();

		ticketAmountPanel.add(lblSubtotal);
		ticketAmountPanel.add(tfSubtotal);
		ticketAmountPanel.add(lblTotal);
		ticketAmountPanel.add(tfTotal, "wrap"); //$NON-NLS-1$

		ticketAmountPanel.add(lblDiscount);
		ticketAmountPanel.add(tfDiscount);
		ticketAmountPanel.add(lblPaid);
		ticketAmountPanel.add(tfPaid, "wrap"); //$NON-NLS-1$

		ticketAmountPanel.add(lblTax);
		ticketAmountPanel.add(tfTax);
		ticketAmountPanel.add(lblDue);
		ticketAmountPanel.add(tfDue, "wrap"); //$NON-NLS-1$

		ticketAmountPanel.add(lblGratuity);
		ticketAmountPanel.add(tfGratuity, "wrap"); //$NON-NLS-1$
		if (delivery) {
			ticketAmountPanel.add(lblDeliveryCharge);
			ticketAmountPanel.add(tfDeliveryCharge, "wrap"); //$NON-NLS-1$
		}

		return ticketAmountPanel;
	}

	@Override
	public void open() {
		super.open();
	}

	public Ticket getTicket() {
		return ticket;
	}

	public void setTicket(Ticket ticket) {
		this.ticket = ticket;
		ticketProcessor.setTicket(ticket);
		paymentView.setTicket(ticket);
		paymentView.updateView();
	}

	@Override
	public void paymentCanceled() {
		setCanceled(true);
		dispose();
	}

	@Override
	public void paymentDone() {
		setCanceled(false);
		dispose();
	}

	@Override
	public void paymentDataChanged() {
		updateView();
		paymentView.updateView();
		ticketViewerTable.updateView();
	}

	@Override
	public void ticketDataChanged() {
		ticket.calculatePrice();
		OrderController.saveOrder(ticket);
		updateView();
		paymentView.updateView();
		refreshOrderView();
	}

	private void refreshOrderView() {
		if (OrderView.getInstance().isVisible())
			OrderView.getInstance().setCurrentTicket(ticket);
	}

	public SettleTicketProcessor getTicketProcessor() {
		return ticketProcessor;
	}

	@Override
	public void refresh() {
		Ticket ticket = TicketDAO.getInstance().loadFullTicket(getTicket().getId());
		setTicket(ticket);
		ticketDataChanged();
	}

	public void settleBartab() throws Exception {
		PosTransaction bartabTransaction = ticket.getBartabTransaction();
		if (bartabTransaction != null && !bartabTransaction.isCaptured() && !bartabTransaction.isVoided()) {
			String message = "Pay using";
			String title = "Payment option";
			String yesButtonText = "Pre-Authorized Tab";
			String noButtonText = "Other Payment";
			int option = POSMessageDialog.showYesNoQuestionDialog(this, message, title, yesButtonText, noButtonText);
			if (option == JOptionPane.YES_OPTION) {
				payUsingPreAuthorizedBartab(bartabTransaction);
				return;
			}
		}

		int option2 = POSMessageDialog.showYesNoQuestionDialog(this, "This will void Pre-Authorized amount in Tab", "Warning", "Void", "Cancel");
		if (option2 != JOptionPane.YES_OPTION) {
			POSMessageDialog.showMessage("Payment canceled");
			setCanceled(true);
			dispose();
			return;
		}
		ticketProcessor.doVoidBartab(bartabTransaction);
		POSMessageDialog.showMessage("Pre-Authorized tab is voided");
	}

	private void payUsingPreAuthorizedBartab(PosTransaction bartabTransaction) throws Exception {
		if (ticket.getGratuityAmount() <= 0) {
			ReceiptPrintService.printTicket(ticket, true);
		}
		else {
			ReceiptPrintService.printTicket(ticket, false);
		}

		double tipsAmount = NumberSelectionDialog2.takeDoubleInput("Enter tips amount", 0.0);
		if (tipsAmount > 0) {
			ticket.setGratuityAmount(tipsAmount);
			ticket.calculatePrice();
		}

		Double dueAmount = ticket.getDueAmount();

		bartabTransaction.setTenderAmount(dueAmount);
		bartabTransaction.setTipsAmount(tipsAmount);
		bartabTransaction.setAmount(dueAmount);
		ticketProcessor.setTenderAmount(dueAmount);
		ticketProcessor.captureBartabTransaction(bartabTransaction);

		ticket.setPaidAmount(ticket.getPaidAmount() + bartabTransaction.getAmount());
		ticket.calculatePrice();

		dueAmount = ticket.getDueAmount() + bartabTransaction.getAmount();

		if (ticket.getDueAmount() == 0.0) {
			ticket.setPaid(true);
			OrderType ticketType = ticket.getOrderType();
			if (ticketType.isCloseOnPaid()) {//fix
				ticket.setClosed(true);
				ticket.setClosingDate(new Date());
			}
		}
		Session session = null;
		Transaction tx = null;
		try {
			session = TicketDAO.getInstance().createNewSession();
			tx = session.beginTransaction();
			TicketDAO.getInstance().update(ticket, session);
			tx.commit();
			ticketProcessor.doAfterSettleTask(bartabTransaction, dueAmount, true);
		} catch (Exception e) {
			if (tx != null) {
				tx.rollback();
			}
			throw e;
		} finally {
			TicketDAO.getInstance().closeSession(session);
		}
	}
}
