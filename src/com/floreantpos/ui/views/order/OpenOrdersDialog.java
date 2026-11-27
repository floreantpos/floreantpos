package com.floreantpos.ui.views.order;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.UIManager;

import org.apache.commons.lang.StringUtils;

import com.floreantpos.IconFactory;
import com.floreantpos.PosLog;
import com.floreantpos.main.Application;
import com.floreantpos.model.Ticket;
import com.floreantpos.model.dao.TicketDAO;
import com.floreantpos.swing.PosButton;
import com.floreantpos.swing.PosUIManager;
import com.floreantpos.ui.dialog.POSDialog;
import com.floreantpos.ui.dialog.POSMessageDialog;
import com.floreantpos.util.CurrencyUtil;
import com.floreantpos.util.NumberUtil;
import com.floreantpos.util.POSUtil;

import net.miginfocom.swing.MigLayout;

/**
 * Today's open (held) tickets, most recently held first. Picking one puts the current order on hold and opens the
 * picked ticket. Opened from the header's Open Orders button.
 */
public class OpenOrdersDialog extends POSDialog {
	private static final Color TEXT = new Color(0x222222);
	private static final Color MUTED = new Color(0x666666);
	private static final Color LINE = new Color(0xE6E6E6);
	private static final Color HOVER = new Color(0xF4F4F4);
	private static final Color PRESS = new Color(0xE4E4E4);

	private Ticket selectedTicket;

	/** Shows the list, then holds the current order and opens the picked ticket. */
	public static void showAndSwitch() {
		try {
			boolean inOrderView = RootView.getInstance().getCurrentView() instanceof OrderView;
			OrderView orderView = OrderView.getInstance();
			Ticket current = inOrderView ? orderView.getCurrentTicket() : null;

			OpenOrdersDialog dialog = new OpenOrdersDialog(current == null ? null : current.getId());
			dialog.open();
			if (dialog.isCanceled() || dialog.selectedTicket == null) {
				return;
			}

			if (inOrderView && current != null) {
				boolean empty = current.getTicketItems() == null || current.getTicketItems().isEmpty();
				if (empty && current.getId() == null) {
					orderView.getTicketView().doCancelOrder(); // nothing worth keeping
				}
				else {
					int choice = askAboutCurrentOrder(current, dialog.selectedTicket);
					if (choice == CHOICE_HOLD) {
						if (!orderView.holdCurrentTicket()) {
							return; // hold refused (permission, empty ticket...): stay on the current order
						}
					}
					else if (choice == CHOICE_DISCARD) {
						orderView.getTicketView().doCancelOrder();
					}
					else {
						return;
					}
				}
			}

			Ticket ticket = TicketDAO.getInstance().loadFullTicket(dialog.selectedTicket.getId());
			if (ticket == null || ticket.isClosed()) {
				POSMessageDialog.showMessage(POSUtil.getFocusedWindow(), "That ticket is no longer open."); //$NON-NLS-1$
				return;
			}
			orderView.setCurrentTicket(ticket);
			RootView.getInstance().showView(OrderView.VIEW_NAME);
		} catch (Exception e) {
			PosLog.error(OpenOrdersDialog.class, e);
			POSMessageDialog.showError(Application.getPosWindow(), e.getMessage(), e);
		}
	}

	private static final int CHOICE_STAY = 0;
	private static final int CHOICE_HOLD = 1;
	private static final int CHOICE_DISCARD = 2;

	/** Asks what happens to the order on screen before switching: hold it, discard it, or stay. */
	private static int askAboutCurrentOrder(Ticket current, Ticket target) {
		final int[] choice = { CHOICE_STAY };
		final POSDialog prompt = new POSDialog(Application.getPosWindow(), "Switch Order"); //$NON-NLS-1$
		prompt.setResizable(false);
		Font base = UIManager.getFont("Label.font"); //$NON-NLS-1$

		boolean isNew = current.getId() == null;
		int items = current.getTicketItems() == null ? 0 : current.getTicketItems().size();
		String currentName = isNew ? "This new order" : "Order #" + current.getId(); //$NON-NLS-1$ //$NON-NLS-2$

		JPanel content = new JPanel(new MigLayout("ins " + px(20) + ", fillx, wrap 1", "[" + px(460) + ",grow,fill]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$
		content.setBackground(Color.WHITE);

		JLabel title = new JLabel("Open Ticket #" + target.getId() + "?"); //$NON-NLS-1$ //$NON-NLS-2$
		title.setFont(base.deriveFont(Font.BOLD, (float) PosUIManager.getFontSize(18)));
		title.setForeground(TEXT);
		content.add(title);

		JLabel what = new JLabel("<html>" + currentName + " is open with " + items + (items == 1 ? " item" : " items") + ", " //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$ //$NON-NLS-5$
				+ CurrencyUtil.getCurrencySymbol() + NumberUtil.formatNumber(current.getTotalAmount()) + ". What should happen to it?</html>"); //$NON-NLS-1$
		what.setFont(base.deriveFont(Font.PLAIN, (float) PosUIManager.getFontSize(14)));
		what.setForeground(MUTED);
		content.add(what, "w " + px(460) + "!, gapbottom " + px(10)); //$NON-NLS-1$ //$NON-NLS-2$

		content.add(choiceButton(prompt, choice, CHOICE_HOLD, "Hold it and switch", //$NON-NLS-1$
				"Saved and kept in Open Orders to finish later.", true)); //$NON-NLS-1$
		content.add(choiceButton(prompt, choice, CHOICE_DISCARD, isNew ? "Discard it and switch" : "Discard my changes and switch", //$NON-NLS-1$ //$NON-NLS-2$
				isNew ? "This new order is not saved and goes away." //$NON-NLS-1$
						: "Changes since it was last saved are lost; the saved order stays open.", false)); //$NON-NLS-1$
		content.add(choiceButton(prompt, choice, CHOICE_STAY, "Stay on this order", "Do not switch.", false)); //$NON-NLS-1$ //$NON-NLS-2$

		prompt.getContentPane().setLayout(new BorderLayout());
		prompt.getContentPane().add(content, BorderLayout.CENTER);
		prompt.pack();
		prompt.open();
		return prompt.isCanceled() ? CHOICE_STAY : choice[0];
	}

	private static PosButton choiceButton(final POSDialog prompt, final int[] choice, final int value, String label, String hint, boolean primary) {
		PosButton b = new PosButton("<html><div style='padding:2px 4px'><b style='font-size:1.05em'>" + label + "</b><br><span style='color:" //$NON-NLS-1$ //$NON-NLS-2$
				+ (primary ? "#FFF3E0" : "#666666") + "'>" + hint + "</span></div></html>"); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$
		b.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
		b.setFont(UIManager.getFont("Label.font").deriveFont(Font.PLAIN, (float) PosUIManager.getFontSize(14))); //$NON-NLS-1$
		if (primary) {
			b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
			b.setBackground(new Color(0xF57C00));
			b.setForeground(Color.WHITE);
			b.setOpaque(true);
			b.setBorder(BorderFactory.createEmptyBorder(px(6), px(12), px(6), px(12)));
		}
		b.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				choice[0] = value;
				prompt.setCanceled(false);
				prompt.dispose();
			}
		});
		return b;
	}

	private boolean newOrderRequested;

	/**
	 * After Hold Order: confirms the order is parked, then offers today's held orders to reopen, or a new order of
	 * the same type.
	 */
	public static void showAfterHold(Ticket held) {
		try {
			OpenOrdersDialog dialog = new OpenOrdersDialog(null, held);
			dialog.open();
			if (dialog.newOrderRequested) {
				if (held != null && held.getOrderType() != null) {
					new com.floreantpos.swing.OrderTypeButton(held.getOrderType()).actionPerformed(null);
				}
				return;
			}
			if (dialog.isCanceled() || dialog.selectedTicket == null) {
				return; // Done: stay on the home screen
			}
			Ticket ticket = TicketDAO.getInstance().loadFullTicket(dialog.selectedTicket.getId());
			if (ticket == null || ticket.isClosed()) {
				POSMessageDialog.showMessage(POSUtil.getFocusedWindow(), "That ticket is no longer open."); //$NON-NLS-1$
				return;
			}
			OrderView.getInstance().setCurrentTicket(ticket);
			RootView.getInstance().showView(OrderView.VIEW_NAME);
		} catch (Exception e) {
			PosLog.error(OpenOrdersDialog.class, e);
			POSMessageDialog.showError(Application.getPosWindow(), e.getMessage(), e);
		}
	}

	public OpenOrdersDialog(Integer currentTicketId) {
		this(currentTicketId, null);
	}

	public OpenOrdersDialog(Integer currentTicketId, Ticket parked) {
		super(Application.getPosWindow(), parked != null ? "Order Parked" : "Open Orders"); //$NON-NLS-1$ //$NON-NLS-2$
		setResizable(false);

		Font base = UIManager.getFont("Label.font"); //$NON-NLS-1$
		JPanel content = new JPanel(new MigLayout("ins " + px(16) + ", fill, wrap 1", "[" + px(520) + ",grow,fill]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		content.setBackground(Color.WHITE);

		if (parked != null) {
			// Confirmation banner: which order was parked and how much.
			JPanel banner = new JPanel(new MigLayout("ins " + px(10) + " " + px(12) + ", fillx, gapx " + px(10), "[][grow,fill]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$ //$NON-NLS-5$
			banner.setBackground(new Color(0xE8F5E9));
			banner.setBorder(BorderFactory.createLineBorder(new Color(0xA5D6A7)));
			JLabel check = new JLabel("\u2714"); //$NON-NLS-1$
			check.setText(null);
			check.setIcon(new com.floreantpos.swing.CheckMarkIcon(px(24), new Color(0x2E7D32))); // painted: fonts may lack the check character
			banner.add(check, "spany 2, aligny center"); //$NON-NLS-1$
			JLabel head = new JLabel("Order #" + parked.getId() + " is parked (on hold)"); //$NON-NLS-1$ //$NON-NLS-2$
			head.setFont(base.deriveFont(Font.BOLD, (float) PosUIManager.getFontSize(17)));
			head.setForeground(new Color(0x1B5E20));
			banner.add(head, "wrap"); //$NON-NLS-1$
			int items = parked.getTicketItems() == null ? 0 : parked.getTicketItems().size();
			JLabel sub = new JLabel(StringUtils.defaultString(parked.getOrderType() != null ? parked.getOrderType().getName() : "") //$NON-NLS-1$
					+ "  \u00B7  " + items + (items == 1 ? " item" : " items") + "  \u00B7  " + CurrencyUtil.getCurrencySymbol() //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$
					+ NumberUtil.formatNumber(parked.getTotalAmount()) + ".  Reopen it any time from the list below or Open Orders."); //$NON-NLS-1$
			sub.setFont(base.deriveFont(Font.PLAIN, (float) PosUIManager.getFontSize(13)));
			sub.setForeground(new Color(0x33691E));
			banner.add(sub);
			content.add(banner, "gapbottom " + px(10)); //$NON-NLS-1$
		}

		JLabel title = new JLabel(parked != null ? "Held orders today \u2014 tap one to reopen" : "Open Orders \u2014 today"); //$NON-NLS-1$ //$NON-NLS-2$
		title.setFont(base.deriveFont(Font.BOLD, (float) PosUIManager.getFontSize(parked != null ? 15 : 18)));
		title.setForeground(TEXT);
		content.add(title, "gapbottom " + px(4)); //$NON-NLS-1$

		List<Ticket> tickets = loadTodaysOpenTickets(currentTicketId);

		JPanel list = new JPanel(new MigLayout("ins 0, gap 0, fillx, wrap 1", "[grow,fill]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		list.setBackground(Color.WHITE);
		if (tickets.isEmpty()) {
			JLabel none = new JLabel("No orders on hold today."); //$NON-NLS-1$
			none.setFont(base.deriveFont(Font.PLAIN, (float) PosUIManager.getFontSize(15)));
			none.setForeground(MUTED);
			none.setBorder(BorderFactory.createEmptyBorder(px(20), px(12), px(20), px(12)));
			list.add(none);
		}
		for (Ticket ticket : tickets) {
			list.add(createRow(ticket, base), "h " + px(62) + "!"); //$NON-NLS-1$ //$NON-NLS-2$
		}

		JScrollPane scroll = new JScrollPane(list);
		scroll.setBorder(BorderFactory.createLineBorder(new Color(0xDADADA)));
		scroll.getVerticalScrollBar().setUnitIncrement(px(20));
		int visibleRows = Math.max(3, Math.min(7, tickets.size()));
		content.add(scroll, "h " + px(visibleRows * 62 + 4) + "!"); //$NON-NLS-1$ //$NON-NLS-2$

		PosButton btnClose = new PosButton(parked != null ? "DONE" : "CLOSE"); //$NON-NLS-1$ //$NON-NLS-2$
		btnClose.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				setCanceled(true);
				dispose();
			}
		});
		if (parked != null) {
			PosButton btnNew = new PosButton("+  NEW ORDER"); //$NON-NLS-1$
			btnNew.setUI(new javax.swing.plaf.basic.BasicButtonUI());
			btnNew.setBackground(new Color(0xF57C00));
			btnNew.setForeground(Color.WHITE);
			btnNew.setOpaque(true);
			btnNew.setFont(base.deriveFont(Font.BOLD, (float) PosUIManager.getFontSize(15)));
			btnNew.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					newOrderRequested = true;
					setCanceled(true);
					dispose();
				}
			});
			JPanel buttons = new JPanel(new MigLayout("ins 0, fillx", "[grow][" + px(130) + "!][" + px(190) + "!]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$
			buttons.setOpaque(false);
			buttons.add(btnClose, "cell 1 0, growx, h " + px(52) + "!"); //$NON-NLS-1$ //$NON-NLS-2$
			buttons.add(btnNew, "cell 2 0, growx, h " + px(52) + "!"); //$NON-NLS-1$ //$NON-NLS-2$
			content.add(buttons, "gaptop " + px(10)); //$NON-NLS-1$
		}
		else {
			content.add(btnClose, "right, w " + px(130) + "!, h " + px(48) + "!, gaptop " + px(10)); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		}

		getContentPane().setLayout(new BorderLayout());
		getContentPane().add(content, BorderLayout.CENTER);
		pack();
	}

	private static int px(int size) {
		return PosUIManager.getSize(size);
	}

	/** Open, not voided, held (last saved) today; the order being edited is left out. Newest first. */
	private static List<Ticket> loadTodaysOpenTickets(Integer currentTicketId) {
		Calendar c = Calendar.getInstance();
		c.set(Calendar.HOUR_OF_DAY, 0);
		c.set(Calendar.MINUTE, 0);
		c.set(Calendar.SECOND, 0);
		c.set(Calendar.MILLISECOND, 0);
		Date startOfDay = c.getTime();

		List<Ticket> result = new ArrayList<Ticket>();
		List<Ticket> open = TicketDAO.getInstance().findOpenTickets();
		if (open != null) {
			for (Ticket t : open) {
				if (t.isClosed() || t.isVoided()) {
					continue;
				}
				if (currentTicketId != null && currentTicketId.equals(t.getId())) {
					continue;
				}
				Date held = heldDate(t);
				if (held == null || held.before(startOfDay)) {
					continue;
				}
				result.add(t);
			}
		}
		Collections.sort(result, new Comparator<Ticket>() {
			public int compare(Ticket a, Ticket b) {
				return heldDate(b).compareTo(heldDate(a));
			}
		});
		return result;
	}

	private static Date heldDate(Ticket t) {
		return t.getActiveDate() != null ? t.getActiveDate() : t.getCreateDate();
	}

	private JPanel createRow(final Ticket ticket, Font base) {
		final JPanel row = new JPanel(new MigLayout("ins 0 " + px(12) + " 0 " + px(14) + ", fill, gapx " + px(12), "[][grow,fill][right]", "[center]")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$ //$NON-NLS-5$
		row.setBackground(Color.WHITE);
		row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE));
		row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

		String orderType = ticket.getOrderType() != null ? ticket.getOrderType().getName() : ticket.getTicketType();
		JLabel icon = new JLabel(orderTypeIcon(orderType, px(30)));
		row.add(icon);

		StringBuilder detail = new StringBuilder(StringUtils.defaultString(orderType));
		if (ticket.getTableNumbers() != null && !ticket.getTableNumbers().isEmpty()) {
			detail.append("  ·  Table ").append(StringUtils.join(ticket.getTableNumbers(), ", ")); //$NON-NLS-1$ //$NON-NLS-2$
		}
		String customer = ticket.getProperty(Ticket.CUSTOMER_NAME);
		if (StringUtils.isNotBlank(customer)) {
			detail.append("  ·  ").append(customer); //$NON-NLS-1$
		}
		detail.append("  ·  held ").append(new SimpleDateFormat("h:mm a", Locale.getDefault()).format(heldDate(ticket))); //$NON-NLS-1$ //$NON-NLS-2$

		JPanel text = new JPanel(new MigLayout("ins 0, gap 0, wrap 1", "[grow,fill]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		text.setOpaque(false);
		JLabel number = new JLabel("Ticket #" + ticket.getId()); //$NON-NLS-1$
		number.setFont(base.deriveFont(Font.BOLD, (float) PosUIManager.getFontSize(16)));
		number.setForeground(TEXT);
		JLabel sub = new JLabel(detail.toString());
		sub.setFont(base.deriveFont(Font.PLAIN, (float) PosUIManager.getFontSize(13)));
		sub.setForeground(MUTED);
		text.add(number);
		text.add(sub);
		row.add(text);

		JLabel total = new JLabel(CurrencyUtil.getCurrencySymbol() + NumberUtil.formatNumber(ticket.getTotalAmount()));
		total.setFont(base.deriveFont(Font.BOLD, (float) PosUIManager.getFontSize(17)));
		total.setForeground(TEXT);
		row.add(total);

		row.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				row.setBackground(HOVER);
			}

			@Override
			public void mouseExited(MouseEvent e) {
				row.setBackground(Color.WHITE);
			}

			@Override
			public void mousePressed(MouseEvent e) {
				row.setBackground(PRESS);
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				if (row.contains(e.getPoint())) {
					selectedTicket = ticket;
					setCanceled(false);
					dispose();
				}
				else {
					row.setBackground(Color.WHITE);
				}
			}
		});
		return row;
	}

	/** The order type's icon from ui_icons (dine in, take out, delivery, bar tab, ...), else a generic order icon. */
	static Icon orderTypeIcon(String orderType, int size) {
		String name = StringUtils.defaultString(orderType).toUpperCase(Locale.ENGLISH);
		String file = "order.png"; //$NON-NLS-1$
		if (name.contains("DINE")) //$NON-NLS-1$
			file = "ordertype_dinein.png"; //$NON-NLS-1$
		else if (name.contains("TAKE")) //$NON-NLS-1$
			file = "ordertype_takeout.png"; //$NON-NLS-1$
		else if (name.contains("DELIVER")) //$NON-NLS-1$
			file = "ordertype_delivery.png"; //$NON-NLS-1$
		else if (name.contains("BAR")) //$NON-NLS-1$
			file = "ordertype_bartab.png"; //$NON-NLS-1$
		else if (name.contains("DRIVE")) //$NON-NLS-1$
			file = "ordertype_drivethru.png"; //$NON-NLS-1$
		else if (name.contains("RETAIL")) //$NON-NLS-1$
			file = "ordertype_retail.png"; //$NON-NLS-1$
		else if (name.contains("CATER")) //$NON-NLS-1$
			file = "ordertype_catering.png"; //$NON-NLS-1$
		else if (name.contains("ONLINE")) //$NON-NLS-1$
			file = "ordertype_online.png"; //$NON-NLS-1$
		return scaled(IconFactory.getIcon("/ui_icons/", file), size); //$NON-NLS-1$
	}

	static Icon scaled(ImageIcon icon, int size) {
		if (icon == null) {
			return null;
		}
		return new ImageIcon(icon.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH));
	}
}
