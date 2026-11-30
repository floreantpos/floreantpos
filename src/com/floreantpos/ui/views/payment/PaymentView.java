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
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.BorderFactory;
import javax.swing.SwingConstants;
import javax.swing.JTextField;

import org.apache.commons.lang.StringUtils;
import org.hibernate.StaleStateException;

import com.floreantpos.IconFactory;
import com.floreantpos.Messages;
import com.floreantpos.POSConstants;
import com.floreantpos.PosLog;
import com.floreantpos.config.TerminalConfig;
import com.floreantpos.model.CashDrawer;
import com.floreantpos.model.Currency;
import com.floreantpos.model.PaymentType;
import com.floreantpos.model.Ticket;
import com.floreantpos.model.dao.TerminalDAO;
import com.floreantpos.model.dao.TicketDAO;
import com.floreantpos.report.ReceiptPrintService;
import com.floreantpos.swing.PaymentIcons;
import com.floreantpos.swing.PosButton;
import com.floreantpos.swing.PosUIManager;
import com.floreantpos.swing.TransparentPanel;
import com.floreantpos.ui.RefreshableView;
import com.floreantpos.ui.dialog.MultiCurrencyTenderDialog;
import com.floreantpos.ui.dialog.POSMessageDialog;
import com.floreantpos.util.CurrencyUtil;
import com.floreantpos.util.DrawerUtil;
import com.floreantpos.util.NumberUtil;
import com.floreantpos.util.POSUtil;

import net.miginfocom.swing.MigLayout;

public class PaymentView extends JPanel {
	private static final String ZERO = "0"; //$NON-NLS-1$

	private static final String REMOVE = "1"; //$NON-NLS-1$

	private PosButton btnGratuity;
	private com.floreantpos.swing.PosButton btnCancel;
	private com.floreantpos.swing.PosButton btnCash;
	private com.floreantpos.swing.PosButton btnPrint;
	private com.floreantpos.swing.PosButton btnCreditCard;
	private com.floreantpos.swing.PosButton btnDebitCard;
	private com.floreantpos.swing.PosButton btnGift;
	private com.floreantpos.swing.PosButton btnOther;

	private com.floreantpos.swing.TransparentPanel calcButtonPanel;
	private javax.swing.JLabel labelDueAmount;
	private javax.swing.JLabel labelTenderedAmount;
	private com.floreantpos.swing.TransparentPanel actionButtonPanel;
	private com.floreantpos.swing.PosButton btn7;
	private com.floreantpos.swing.PosButton btnDot;
	private com.floreantpos.swing.PosButton btn0;
	private com.floreantpos.swing.PosButton btnClear;
	private com.floreantpos.swing.PosButton btn8;
	private com.floreantpos.swing.PosButton btn9;
	private com.floreantpos.swing.PosButton btn4;
	private com.floreantpos.swing.PosButton btn5;
	private com.floreantpos.swing.PosButton btn6;
	private com.floreantpos.swing.PosButton btn3;
	private com.floreantpos.swing.PosButton btn2;
	private com.floreantpos.swing.PosButton btn1;
	private com.floreantpos.swing.PosButton btn00;
	private com.floreantpos.swing.PosButton btnNextAmount;

	private com.floreantpos.swing.PosButton btnAmount1;
	private com.floreantpos.swing.PosButton btnAmount2;
	private com.floreantpos.swing.PosButton btnAmount5;
	private com.floreantpos.swing.PosButton btnAmount10;
	private com.floreantpos.swing.PosButton btnAmount20;
	private com.floreantpos.swing.PosButton btnAmount50;
	private com.floreantpos.swing.PosButton btnAmount100;
	private com.floreantpos.swing.PosButton btnExactAmount;
	private com.floreantpos.swing.PosButton btnNoSale;

	private JTextField txtTenderedAmount;
	private JTextField txtDueAmount;
	private JLabel txtTotalAmount;
	private JLabel txtPaidAmount;
	private PosButton btnDiscount;

	private boolean clearPreviousAmount = true;
	private Ticket ticket;
	private SettleTicketProcessor ticketProcessor;
	private RefreshableView refreshableView;

	public PaymentView(SettleTicketProcessor ticketProcessor, RefreshableView refreshableView) {
		this.ticketProcessor = ticketProcessor;
		this.refreshableView = refreshableView;
		initComponents();
	}

	private void initComponents() {

		setLayout(new MigLayout("fill, ins 0", "[grow 78,fill][grow 22,fill]", ""));

		JPanel leftPanel = new JPanel(new BorderLayout(5, 5));

		TransparentPanel transparentPanel1 = new TransparentPanel(new BorderLayout(5, 5));

		labelDueAmount = new javax.swing.JLabel();
		labelTenderedAmount = new javax.swing.JLabel();
		txtDueAmount = new JTextField();
		txtTenderedAmount = new JTextField();

		Font font1 = new java.awt.Font("Tahoma", 1, PosUIManager.getFontSize(20)); // NOI18N //$NON-NLS-1$
		Font font2 = new java.awt.Font("Arial", Font.PLAIN, PosUIManager.getFontSize(34)); // NOI18N //$NON-NLS-1$

		// Total, Paid, Due and Tendered in one compact block; Tendered is the field the keypad types into.
		String currency = " " + CurrencyUtil.getCurrencySymbol(); //$NON-NLS-1$
		Font labelFont = UIManager.getFont("Label.font").deriveFont(Font.PLAIN, (float) PosUIManager.getFontSize(15)); //$NON-NLS-1$
		Font valueFont = UIManager.getFont("Label.font").deriveFont(Font.PLAIN, (float) PosUIManager.getFontSize(18)); //$NON-NLS-1$
		Font dueFont = UIManager.getFont("Label.font").deriveFont(Font.BOLD, (float) PosUIManager.getFontSize(20)); //$NON-NLS-1$
		Font tenderFont = UIManager.getFont("Label.font").deriveFont(Font.BOLD, (float) PosUIManager.getFontSize(24)); //$NON-NLS-1$
		Color muted = new Color(0x555555);
		Color line = new Color(0xDADADA);

		JLabel labelTotal = amountLabel("Total:" + currency, labelFont, muted); //$NON-NLS-1$
		JLabel labelPaid = amountLabel("Paid:" + currency, labelFont, muted); //$NON-NLS-1$
		labelDueAmount = amountLabel("Due:" + currency, dueFont, new Color(0x222222)); //$NON-NLS-1$
		labelTenderedAmount = amountLabel("Tendered:" + currency, dueFont, new Color(0x222222)); //$NON-NLS-1$

		txtTotalAmount = amountValue(valueFont);
		txtPaidAmount = amountValue(valueFont);
		txtDueAmount = new JTextField();
		txtDueAmount.setFont(dueFont);
		txtDueAmount.setEditable(false);
		txtDueAmount.setFocusable(false);
		txtDueAmount.setOpaque(false);
		txtDueAmount.setBorder(BorderFactory.createEmptyBorder(0, PosUIManager.getSize(10), 0, PosUIManager.getSize(10)));
		txtDueAmount.setHorizontalAlignment(javax.swing.JTextField.RIGHT);

		txtTenderedAmount = new JTextField();
		txtTenderedAmount.setFont(tenderFont);
		txtTenderedAmount.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
		txtTenderedAmount.setBackground(Color.WHITE);
		txtTenderedAmount.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0xF57C00), 2),
				BorderFactory.createEmptyBorder(PosUIManager.getSize(4), PosUIManager.getSize(10), PosUIManager.getSize(4), PosUIManager.getSize(10))));

		transparentPanel1.setLayout(new MigLayout("ins 4 0 6 0, fillx, gapy 0", "[right][grow,fill]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		transparentPanel1.add(labelTotal);
		transparentPanel1.add(txtTotalAmount, "wrap"); //$NON-NLS-1$
		transparentPanel1.add(labelPaid);
		transparentPanel1.add(txtPaidAmount, "wrap"); //$NON-NLS-1$
		JPanel rule = new JPanel();
		rule.setBackground(line);
		transparentPanel1.add(rule, "span 2, growx, h 1!, gaptop 4, gapbottom 4, wrap"); //$NON-NLS-1$
		transparentPanel1.add(labelDueAmount);
		transparentPanel1.add(txtDueAmount, "wrap"); //$NON-NLS-1$
		transparentPanel1.add(labelTenderedAmount, "gaptop 6"); //$NON-NLS-1$
		transparentPanel1.add(txtTenderedAmount, "gaptop 6"); //$NON-NLS-1$

		leftPanel.add(transparentPanel1, BorderLayout.NORTH);

		calcButtonPanel = new com.floreantpos.swing.TransparentPanel();
		calcButtonPanel.setLayout(new MigLayout("wrap 4,fill, ins 0 0 4 0", "sg, fill", "[sg key,grow,fill][sg key,grow,fill][sg key,grow,fill][sg key,grow,fill][sg key,grow,fill][grow 0][grow 0]")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$

		btnNextAmount = new com.floreantpos.swing.PosButton();
		btnAmount1 = new com.floreantpos.swing.PosButton();
		btnAmount1.setFont(font2);

		btnAmount2 = new com.floreantpos.swing.PosButton();
		btnAmount2.setFont(font2);

		btnAmount5 = new com.floreantpos.swing.PosButton();
		btnAmount5.setFont(font2);

		btnAmount10 = new com.floreantpos.swing.PosButton();
		btnAmount10.setFont(font2);

		btnAmount20 = new com.floreantpos.swing.PosButton();
		btnAmount20.setFont(font2);

		btnAmount50 = new com.floreantpos.swing.PosButton();
		btnAmount50.setFont(font2);

		btnAmount100 = new com.floreantpos.swing.PosButton();
		btnAmount100.setFont(font2);

		btnExactAmount = new com.floreantpos.swing.PosButton();

		btnNoSale = new com.floreantpos.swing.PosButton();

		btn7 = new com.floreantpos.swing.PosButton();
		btn8 = new com.floreantpos.swing.PosButton();
		btn9 = new com.floreantpos.swing.PosButton();
		btn4 = new com.floreantpos.swing.PosButton();
		btn5 = new com.floreantpos.swing.PosButton();
		btn6 = new com.floreantpos.swing.PosButton();
		btn1 = new com.floreantpos.swing.PosButton();
		btn2 = new com.floreantpos.swing.PosButton();
		btn3 = new com.floreantpos.swing.PosButton();
		btn0 = new com.floreantpos.swing.PosButton();
		btnDot = new com.floreantpos.swing.PosButton();
		btnClear = new com.floreantpos.swing.PosButton();
		btn00 = new com.floreantpos.swing.PosButton();

		btnAmount1.setForeground(Color.blue);
		btnAmount1.setAction(nextButtonAction);
		btnAmount1.setText(Messages.getString("PaymentView.1")); //$NON-NLS-1$
		btnAmount1.setActionCommand("1"); //$NON-NLS-1$
		btnAmount1.setFocusable(false);
		calcButtonPanel.add(btnAmount1);

		btn7.setAction(calAction);
		btn7.setText("7");
		btn7.setFont(font2);
		//btn7.setIcon(IconFactory.getIcon("/ui_icons/", "7.png")); // NOI18N //$NON-NLS-1$ //$NON-NLS-2$
		btn7.setActionCommand("7"); //$NON-NLS-1$
		btn7.setFocusable(false);
		calcButtonPanel.add(btn7);

		btn8.setAction(calAction);
		btn8.setText("8");
		btn8.setFont(font2);
		//btn8.setIcon(IconFactory.getIcon("/ui_icons/", "8.png")); // NOI18N //$NON-NLS-1$ //$NON-NLS-2$
		btn8.setActionCommand("8"); //$NON-NLS-1$
		btn8.setFocusable(false);
		calcButtonPanel.add(btn8);

		btn9.setAction(calAction);
		btn9.setText("9");
		btn9.setFont(font2);
		//btn9.setIcon(IconFactory.getIcon("/ui_icons/", "9.png")); // NOI18N //$NON-NLS-1$ //$NON-NLS-2$
		btn9.setActionCommand("9"); //$NON-NLS-1$
		btn9.setFocusable(false);
		calcButtonPanel.add(btn9);

		btnAmount2.setForeground(Color.blue);
		btnAmount2.setAction(nextButtonAction);
		btnAmount2.setText(Messages.getString("PaymentView.10")); //$NON-NLS-1$
		btnAmount2.setActionCommand("2"); //$NON-NLS-1$
		btnAmount2.setFocusable(false);

		calcButtonPanel.add(btnAmount2);

		btn4.setAction(calAction);
		btn4.setText("4");
		btn4.setFont(font2);
		//btn4.setIcon(IconFactory.getIcon("/ui_icons/", "4.png")); // NOI18N //$NON-NLS-1$ //$NON-NLS-2$
		btn4.setActionCommand("4"); //$NON-NLS-1$
		btn4.setFocusable(false);
		calcButtonPanel.add(btn4);

		btn5.setAction(calAction);
		btn5.setText("5");
		btn5.setFont(font2);
		//btn5.setIcon(IconFactory.getIcon("/ui_icons/", "5.png")); // NOI18N //$NON-NLS-1$ //$NON-NLS-2$
		btn5.setActionCommand("5"); //$NON-NLS-1$
		btn5.setFocusable(false);
		calcButtonPanel.add(btn5);

		btn6.setAction(calAction);
		btn6.setText("6");
		btn6.setFont(font2);
		//btn6.setIcon(IconFactory.getIcon("/ui_icons/", "6.png")); // NOI18N //$NON-NLS-1$ //$NON-NLS-2$
		btn6.setActionCommand("6"); //$NON-NLS-1$
		btn6.setFocusable(false);
		calcButtonPanel.add(btn6);

		btnAmount5.setForeground(Color.blue);
		btnAmount5.setAction(nextButtonAction);
		btnAmount5.setText(Messages.getString("PaymentView.12")); //$NON-NLS-1$
		btnAmount5.setActionCommand("5"); //$NON-NLS-1$
		btnAmount5.setFocusable(false);

		calcButtonPanel.add(btnAmount5);

		btn1.setAction(calAction);
		btn1.setText("1");
		btn1.setFont(font2);
		//btn1.setIcon(IconFactory.getIcon("/ui_icons/", "1.png")); // NOI18N //$NON-NLS-1$ //$NON-NLS-2$
		btn1.setActionCommand(REMOVE);
		btn1.setFocusable(false);
		calcButtonPanel.add(btn1);

		btn2.setAction(calAction);
		btn2.setText("2");
		btn2.setFont(font2);
		//btn2.setIcon(IconFactory.getIcon("/ui_icons/", "2.png")); // NOI18N //$NON-NLS-1$ //$NON-NLS-2$
		btn2.setActionCommand("2"); //$NON-NLS-1$
		btn2.setFocusable(false);
		calcButtonPanel.add(btn2);

		btn3.setAction(calAction);
		btn3.setText("3");
		btn3.setFont(font2);
		//btn3.setIcon(IconFactory.getIcon("/ui_icons/", "3.png")); // NOI18N //$NON-NLS-1$ //$NON-NLS-2$
		btn3.setActionCommand("3"); //$NON-NLS-1$
		btn3.setFocusable(false);
		calcButtonPanel.add(btn3);

		btnAmount10.setForeground(Color.blue);
		btnAmount10.setAction(nextButtonAction);
		btnAmount10.setText(Messages.getString("PaymentView.14")); //$NON-NLS-1$
		btnAmount10.setActionCommand("10"); //$NON-NLS-1$
		btnAmount10.setFocusable(false);
		calcButtonPanel.add(btnAmount10, "grow"); //$NON-NLS-1$

		btn0.setAction(calAction);
		btn0.setText("0");
		btn0.setFont(font2);
		//btn0.setIcon(IconFactory.getIcon("/ui_icons/", "0.png")); // NOI18N //$NON-NLS-1$ //$NON-NLS-2$
		btn0.setActionCommand(ZERO);
		btn0.setFocusable(false);
		calcButtonPanel.add(btn0);

		btn00.setFont(new Font("Arial", Font.PLAIN, 30)); //$NON-NLS-1$
		btn00.setAction(calAction);
		btn00.setText(Messages.getString("PaymentView.18")); //$NON-NLS-1$
		btn00.setActionCommand("00"); //$NON-NLS-1$
		btn00.setFocusable(false);
		calcButtonPanel.add(btn00);

		btnDot.setAction(calAction);
		btnDot.setIcon(IconFactory.getIcon("/ui_icons/", "dot.png")); // NOI18N //$NON-NLS-1$ //$NON-NLS-2$
		btnDot.setActionCommand("."); //$NON-NLS-1$
		btnDot.setFocusable(false);
		calcButtonPanel.add(btnDot);

		btnAmount20.setForeground(Color.BLUE);
		btnAmount20.setAction(nextButtonAction);
		btnAmount20.setText("20"); //$NON-NLS-1$
		btnAmount20.setActionCommand("20"); //$NON-NLS-1$
		btnAmount20.setFocusable(false);
		calcButtonPanel.add(btnAmount20, "grow"); //$NON-NLS-1$

		btnAmount50.setForeground(Color.blue);
		btnAmount50.setAction(nextButtonAction);
		btnAmount50.setText("50"); //$NON-NLS-1$
		btnAmount50.setActionCommand("50"); //$NON-NLS-1$
		btnAmount50.setFocusable(false);
		calcButtonPanel.add(btnAmount50, "grow"); //$NON-NLS-1$

		btnAmount100.setForeground(Color.blue);
		btnAmount100.setAction(nextButtonAction);
		btnAmount100.setText("100"); //$NON-NLS-1$
		btnAmount100.setActionCommand("100"); //$NON-NLS-1$
		btnAmount100.setFocusable(false);
		calcButtonPanel.add(btnAmount100, "grow"); //$NON-NLS-1$

		btnClear.setAction(calAction);
		btnClear.setIcon(IconFactory.getIcon("/ui_icons/", "clear.png")); // NOI18N //$NON-NLS-1$ //$NON-NLS-2$
		btnClear.setText(Messages.getString("PaymentView.38")); //$NON-NLS-1$
		btnClear.setFocusable(false);
		calcButtonPanel.add(btnClear, "wrap");

		btnExactAmount.setAction(nextButtonAction);
		btnExactAmount.setText(Messages.getString("PaymentView.20")); //$NON-NLS-1$
		btnExactAmount.setActionCommand("exactAmount"); //$NON-NLS-1$
		btnExactAmount.setFocusable(false);

		btnNoSale.setAction(nextButtonAction);
		btnNoSale.setText("NO SALE");
		btnNoSale.setActionCommand("noSale");
		btnNoSale.setFocusable(false);

		btnNextAmount.setAction(nextButtonAction);
		btnNextAmount.setText(Messages.getString("PaymentView.23")); //$NON-NLS-1$
		btnNextAmount.setActionCommand("nextAmount"); //$NON-NLS-1$
		btnNextAmount.setFocusable(false);

		JPanel centerPanel = new JPanel(new GridLayout(1, 0, 5, 5));
		centerPanel.add(btnExactAmount);
		centerPanel.add(btnNoSale);
		centerPanel.add(btnNextAmount);

		calcButtonPanel.add(centerPanel, "span 4,growx,h " + PosUIManager.getSize(64) + "!"); //$NON-NLS-1$

		btnGratuity = new PosButton(com.floreantpos.POSConstants.ADD_GRATUITY_TEXT);
		btnGratuity.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				doSetGratuity();
			}
		});

		btnDiscount = new PosButton(com.floreantpos.POSConstants.COUPON_DISCOUNT);
		btnDiscount.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ticketProcessor.doApplyCoupon();
			}
		});

		btnPrint = new com.floreantpos.swing.PosButton(POSConstants.PRINT_TICKET);
		btnPrint.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				try {
					printTicket();
				} catch (Exception exception) {
					PosLog.error(getClass(), exception);
				}
			}
		});

		JPanel panel4 = new JPanel(new GridLayout(1, 0, 5, 5));
		panel4.add(btnGratuity);
		panel4.add(btnDiscount);
		panel4.add(btnPrint);

		calcButtonPanel.add(panel4, "span 4,growx,h " + PosUIManager.getSize(64) + "!"); //$NON-NLS-1$
		leftPanel.add(calcButtonPanel, BorderLayout.CENTER);

		actionButtonPanel = new com.floreantpos.swing.TransparentPanel();
		actionButtonPanel.setOpaque(true);
		actionButtonPanel.setLayout(new MigLayout("hidemode 3,wrap 1, ins 8 0 4 5, fill", "sg, fill", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		//actionButtonPanel.setPreferredSize(PosUIManager.getSize(120, 0));

		int width = PosUIManager.getSize(100);
		int iconSize = PosUIManager.getSize(34);

		btnCash = new com.floreantpos.swing.PosButton(Messages.getString("PaymentView.31")); //$NON-NLS-1$
		actionButtonPanel.add(btnCash, "grow,wmin " + width); //$NON-NLS-1$ //$NON-NLS-2$
		PaymentIcons.apply(btnCash, PaymentIcons.cash(iconSize));
		btnCash.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				doPayByCash();
			}
		});

		PosButton btnMultiCurrencyCash = new com.floreantpos.swing.PosButton("MULTI CURRENCY CASH"); //$NON-NLS-1$
		actionButtonPanel.add(btnMultiCurrencyCash, "grow,wmin " + width); //$NON-NLS-1$ //$NON-NLS-2$
		PaymentIcons.apply(btnMultiCurrencyCash, PaymentIcons.multiCurrency(iconSize));
		btnMultiCurrencyCash.setVisible(TerminalConfig.isEnabledMultiCurrency());
		btnMultiCurrencyCash.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				try {
					List<Currency> currencyList = CurrencyUtil.getAllCurrency();
					if (currencyList.size() > 1) {
						if (!adjustCashDrawerBalance(currencyList)) {
							return;
						}
					}
					double x = NumberUtil.parse(txtTenderedAmount.getText()).doubleValue();

					if (x <= 0) {
						POSMessageDialog.showError(Messages.getString("PaymentView.32")); //$NON-NLS-1$
						return;
					}
					ticketProcessor.doSettle(PaymentType.CASH, x);
				} catch (Exception e) {
					org.apache.commons.logging.LogFactory.getLog(getClass()).error(e);
				}
			}
		});

		btnCreditCard = new PosButton("CREDIT CARD"); //$NON-NLS-1$
		actionButtonPanel.add(btnCreditCard, "grow,wmin " + width); //$NON-NLS-1$ //$NON-NLS-2$
		PaymentIcons.apply(btnCreditCard, PaymentIcons.creditCard(iconSize));
		btnCreditCard.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
					ticketProcessor.doSettle(PaymentType.CREDIT_CARD, getTenderedAmount());
				} catch (StaleStateException x) {
					POSMessageDialog.showMessageDialogWithReloadButton(POSUtil.getFocusedWindow(), refreshableView);
				} catch (Exception e1) {
					POSMessageDialog.showError(POSUtil.getFocusedWindow(), e1.getMessage());
					setTicket(TicketDAO.getInstance().loadFullTicket(ticket.getId()));
				}
			}
		});

		btnDebitCard = new PosButton("DEBIT CARD");
		actionButtonPanel.add(btnDebitCard, "grow,wmin " + width);
		PaymentIcons.apply(btnDebitCard, PaymentIcons.debitCard(iconSize));
		btnDebitCard.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				try {
					ticketProcessor.doSettle(PaymentType.DEBIT_CARD, getTenderedAmount());
				} catch (StaleStateException x) {
					POSMessageDialog.showMessageDialogWithReloadButton(POSUtil.getFocusedWindow(), refreshableView);
				} catch (Exception exception) {
					POSMessageDialog.showError(POSUtil.getFocusedWindow(), exception.getMessage());
				}
			}
		});

		btnGift = new PosButton(Messages.getString("PaymentView.35")); //$NON-NLS-1$
		actionButtonPanel.add(btnGift, "grow,wmin " + width); //$NON-NLS-1$ //$NON-NLS-2$
		PaymentIcons.apply(btnGift, PaymentIcons.gift(iconSize));
		btnGift.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
					ticketProcessor.doSettle(PaymentType.GIFT_CERTIFICATE, getTenderedAmount());
				} catch (Exception e1) {
					PosLog.error(PaymentView.class, e1.getMessage().toString());
				}
			}
		});

		btnOther = new PosButton("OTHER"); //$NON-NLS-1$
		actionButtonPanel.add(btnOther, "grow,wmin " + width); //$NON-NLS-1$ //$NON-NLS-2$
		PaymentIcons.apply(btnOther, PaymentIcons.other(iconSize));
		btnOther.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
					ticketProcessor.doSettle(PaymentType.CUSTOM_PAYMENT, getTenderedAmount());
				} catch (Exception e1) {
					PosLog.error(PaymentView.class, e1.getMessage().toString());
				}
			}
		});

		btnCancel = new com.floreantpos.swing.PosButton(POSConstants.CANCEL.toUpperCase());
		actionButtonPanel.add(btnCancel, "grow,wmin " + width); //$NON-NLS-1$ //$NON-NLS-2$
		PaymentIcons.apply(btnCancel, PaymentIcons.cancel(iconSize));
		btnCancel.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				btnCancelActionPerformed(evt);
			}
		});

		//rightPanel.add(actionButtonPanel, BorderLayout.EAST);

		add(leftPanel, "cell 0 0,grow");
		add(actionButtonPanel, "cell 1 0,grow");

	}// </editor-fold>//GEN-END:initComponents

	protected boolean adjustCashDrawerBalance(List<Currency> currencyList) {
		Ticket ticket = ticketProcessor.getTicket();
		MultiCurrencyTenderDialog dialog = new MultiCurrencyTenderDialog(ticket, currencyList);
		dialog.pack();
		dialog.open();

		if (dialog.isCanceled()) {
			return false;
		}
		txtTenderedAmount.setText(NumberUtil.format3DigitNumber(dialog.getTenderedAmount()));
		CashDrawer cashDrawer = dialog.getCashDrawer();
		try {
			TerminalDAO.getInstance().performBatchSave(cashDrawer);
		} catch (Exception ex) {
			POSMessageDialog.showError(POSUtil.getFocusedWindow(), ex.getMessage());
			return false;
		}
		return true;
	}

	protected void removeKalaId() {
		Ticket ticket = ticketProcessor.getTicket();
		ticket.getProperties().remove(SettleTicketDialog.LOYALTY_ID);
		TicketDAO.getInstance().saveOrUpdate(ticket);

		POSMessageDialog.showMessage(Messages.getString("PaymentView.0")); //$NON-NLS-1$
	}

	public void addMyKalaId() {
		String loyaltyid = JOptionPane.showInputDialog(Messages.getString("PaymentView.64")); //$NON-NLS-1$

		if (StringUtils.isEmpty(loyaltyid)) {
			return;
		}

		Ticket ticket = ticketProcessor.getTicket();
		ticket.addProperty(SettleTicketDialog.LOYALTY_ID, loyaltyid);
		TicketDAO.getInstance().saveOrUpdate(ticket);

		POSMessageDialog.showMessage(Messages.getString("PaymentView.65")); //$NON-NLS-1$
	}

	protected void doSetGratuity() {
		ticketProcessor.doSetGratuity();
	}

	protected void doTaxExempt() {
	}

	private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
		ticketProcessor.cancelPayment();
	}

	Action calAction = new AbstractAction() {
		public void actionPerformed(ActionEvent e) {

			JTextField textField = txtTenderedAmount;

			PosButton button = (PosButton) e.getSource();
			String command = button.getActionCommand();
			if (command.equals(Messages.getString("PaymentView.66"))) { //$NON-NLS-1$
				textField.setText(ZERO);
			}
			else if (command.equals(".")) { //$NON-NLS-1$
				if (textField.getText().indexOf('.') < 0) {
					textField.setText(textField.getText() + "."); //$NON-NLS-1$
				}
			}
			else {
				if (clearPreviousAmount) {
					textField.setText(""); //$NON-NLS-1$
					clearPreviousAmount = false;
				}
				String string = textField.getText();
				int index = string.indexOf('.');
				if (index < 0) {
					double value = 0;
					try {
						value = Double.parseDouble(string);
					} catch (NumberFormatException x) {
						Toolkit.getDefaultToolkit().beep();
					}
					if (value == 0) {
						textField.setText(command);
					}
					else {
						textField.setText(string + command);
					}
				}
				else {
					textField.setText(string + command);
				}
			}
		}
	};

	Action nextButtonAction = new AbstractAction() {
		public void actionPerformed(ActionEvent e) {

			try {
				DecimalFormat format = new DecimalFormat("##.00"); //$NON-NLS-1$

				PosButton button = (PosButton) e.getSource();

				String command = button.getActionCommand();

				if (command.equals("exactAmount")) { //$NON-NLS-1$
					double dueAmount = getDueAmount();
					txtTenderedAmount.setText(NumberUtil.formatNumber(dueAmount));
				}
				else if (command.equals("nextAmount")) { //$NON-NLS-1$

					double dd = NumberUtil.parse(txtDueAmount.getText()).doubleValue();
					double amount = Math.ceil(dd);

					txtTenderedAmount.setText(String.valueOf(format.format(amount)));
				}
				else if (command.equals("noSale")) {
					DrawerUtil.kickDrawer();
				}
				else {
					if (clearPreviousAmount) {
						txtTenderedAmount.setText("0"); //$NON-NLS-1$
						clearPreviousAmount = false;
					}

					double x = NumberUtil.parse(txtTenderedAmount.getText()).doubleValue();//FIXME: what if exception occurs?
					double y = Double.parseDouble(command);
					double z = x + y;
					txtTenderedAmount.setText(String.valueOf(format.format(z)));
				}
			} catch (Exception e2) {
				org.apache.commons.logging.LogFactory.getLog(getClass()).error(e2);
			}
		}
	};

	private static JLabel amountLabel(String text, Font font, Color color) {
		JLabel label = new JLabel(text);
		label.setFont(font);
		label.setForeground(color);
		return label;
	}

	private static JLabel amountValue(Font font) {
		JLabel label = new JLabel();
		label.setFont(font);
		label.setForeground(new Color(0x222222));
		label.setHorizontalAlignment(SwingConstants.RIGHT);
		label.setBorder(BorderFactory.createEmptyBorder(0, PosUIManager.getSize(10), 0, PosUIManager.getSize(10)));
		return label;
	}

	public void updateView() {
		double dueAmount = getDueAmount();

		Ticket t = getTicket();
		txtTotalAmount.setText(t == null ? "" : NumberUtil.formatNumber(t.getTotalAmount())); //$NON-NLS-1$
		txtPaidAmount.setText(t == null ? "" : NumberUtil.formatNumber(t.getPaidAmount())); //$NON-NLS-1$
		txtDueAmount.setForeground(dueAmount > 0.001 ? new Color(0xC62828) : new Color(0x222222));
		txtDueAmount.setText(NumberUtil.formatNumber(dueAmount));
		txtTenderedAmount.setText(NumberUtil.formatNumber(dueAmount));
	}

	public double getTenderedAmount() throws ParseException {
		double doubleValue = NumberUtil.parse(txtTenderedAmount.getText()).doubleValue();
		return doubleValue;
	}

	protected double getDueAmount() {
		return getTicket().getDueAmount();
	}

	public void setDefaultFocus() {
		txtTenderedAmount.requestFocus();
	}

	private void doPayByCash() {
		try {
			//			if (!POSUtil.checkDrawerAssignment()) {
			//				return;
			//			}

			if (ticket == null || ticket.getTicketItems() == null || ticket.getTicketItems().size() == 0) {
				POSMessageDialog.showError(POSUtil.getFocusedWindow(), "Ticket is empty!");
				return;
			}

			double terderAmount = NumberUtil.parse(txtTenderedAmount.getText()).doubleValue();

			if (terderAmount < 0) {
				POSMessageDialog.showError(Messages.getString("PaymentView.32")); //$NON-NLS-1$
				return;
			}
			ticketProcessor.doSettle(PaymentType.CASH, terderAmount);
		} catch (StaleStateException x) {
			POSMessageDialog.showMessageDialogWithReloadButton(POSUtil.getFocusedWindow(), refreshableView);
		} catch (Exception e) {
			POSMessageDialog.showError(POSUtil.getFocusedWindow(), e.getMessage().toString());
			org.apache.commons.logging.LogFactory.getLog(getClass()).error(e);
		}
	}

	public Ticket getTicket() {
		return ticket;
	}

	public void setTicket(Ticket ticket) {
		this.ticket = ticket;
		ticketProcessor.setTicket(ticket);
		updateView();
	}

	private void printTicket() {
		Ticket ticket = ticketProcessor.getTicket();
		com.floreantpos.extension.PaymentGatewayPlugin gateway = com.floreantpos.config.CardConfig.getPaymentGateway();
		boolean gatewayPrints = gateway != null && gateway.printUsingThisTerminal();
		if (!gatewayPrints && !com.floreantpos.ui.dialog.ReceiptPrinterSetupDialog.ensureReceiptPrinter()) {
			return;
		}
		boolean addTipsLater = ticket.getOrderType().isAllowToAddTipsLater();
		double gratuityAmount = ticket.getGratuityAmount();
		if (addTipsLater && gratuityAmount <= 0) {
			ReceiptPrintService.printTicket(ticket, true);
		}
		else {
			ReceiptPrintService.printTicket(ticket, false);
		}
	}

}
