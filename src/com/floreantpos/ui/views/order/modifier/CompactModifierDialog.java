package com.floreantpos.ui.views.order.modifier;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

import net.miginfocom.swing.MigLayout;

import com.floreantpos.POSConstants;
import com.floreantpos.main.Application;
import com.floreantpos.model.MenuItemModifierGroup;
import com.floreantpos.model.MenuModifier;
import com.floreantpos.model.ModifierGroup;
import com.floreantpos.model.Multiplier;
import com.floreantpos.model.OrderType;
import com.floreantpos.model.TicketItem;
import com.floreantpos.model.TicketItemModifier;
import com.floreantpos.model.dao.MultiplierDAO;
import com.floreantpos.swing.PosButton;
import com.floreantpos.swing.PosUIManager;
import com.floreantpos.swing.ToggleSwitchButton;
import com.floreantpos.ui.dialog.POSDialog;
import com.floreantpos.ui.dialog.POSMessageDialog;
import com.floreantpos.util.CurrencyUtil;
import com.floreantpos.util.NumberUtil;

/**
 * Small "Modifiers / Options" dialog: every modifier group listed top to bottom, each
 * modifier as a name with an on/off switch, and a one-line summary of the selection with
 * prices and the item total underneath. Used instead of the full-screen
 * {@link ModifierSelectionDialog} when the terminal setting "Modifier window: compact" is on.
 */
public class CompactModifierDialog extends POSDialog {

	private final ModifierSelectionModel model;
	private final TicketItem ticketItem;
	private final Multiplier defaultMultiplier;
	private final List<MenuItemModifierGroup> groups = new ArrayList<MenuItemModifierGroup>();
	private final Map<MenuModifier, ToggleSwitchButton> switches = new LinkedHashMap<MenuModifier, ToggleSwitchButton>();
	private final JTextArea taSummary = new JTextArea();
	private final JLabel lblTotal = new JLabel();

	public CompactModifierDialog(ModifierSelectionModel model) {
		super(Application.getPosWindow(), "Modifiers / Options", true); //$NON-NLS-1$
		this.model = model;
		this.ticketItem = model.getTicketItem();
		this.defaultMultiplier = findDefaultMultiplier();
		createUI();
		updateSummary();
	}

	private static Multiplier findDefaultMultiplier() {
		List<Multiplier> multipliers = MultiplierDAO.getInstance().findAll();
		if (multipliers != null) {
			for (Multiplier m : multipliers) {
				if (m.isDefaultMultiplier()) {
					return m;
				}
			}
		}
		return null;
	}

	private void createUI() {
		JPanel content = new JPanel(new BorderLayout(0, px(8)));
		content.setBorder(new EmptyBorder(px(10), px(12), px(10), px(12)));

		JLabel lblTitle = new JLabel(model.getMenuItem().getDisplayName() + "  —  Modifiers / Options"); //$NON-NLS-1$
		lblTitle.setFont(lblTitle.getFont().deriveFont(Font.BOLD, (float) px(16)));
		content.add(lblTitle, BorderLayout.NORTH);

		JPanel list = new JPanel(new MigLayout("fillx, wrap 2, ins 0, gapy " + px(2), "[grow,fill][]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		Font groupFont = getFont().deriveFont(Font.BOLD, (float) px(13));
		Font nameFont = getFont().deriveFont(Font.PLAIN, (float) px(14));

		List<MenuItemModifierGroup> itemGroups = model.getMenuItem().getMenuItemModiferGroups();
		if (itemGroups != null) {
			groups.addAll(itemGroups);
			Collections.sort(groups, new Comparator<MenuItemModifierGroup>() {
				@Override
				public int compare(MenuItemModifierGroup a, MenuItemModifierGroup b) {
					return b.getSortOrder() - a.getSortOrder(); // same order as the full-screen dialog
				}
			});
		}

		boolean first = true;
		for (MenuItemModifierGroup itemGroup : groups) {
			ModifierGroup group = itemGroup.getModifierGroup();
			Set<MenuModifier> modifierSet = group.getModifiers();
			if (modifierSet == null || modifierSet.isEmpty()) {
				continue;
			}
			group.setMenuItemModifierGroup(itemGroup);

			JLabel lblGroup = new JLabel(group.getDisplayName().toUpperCase() + "   " + describeLimits(itemGroup)); //$NON-NLS-1$
			lblGroup.setFont(groupFont);
			lblGroup.setForeground(new Color(0x546E7A));
			lblGroup.setBorder(new MatteBorder(0, 0, 1, 0, new Color(0xCFD8DC)));
			list.add(lblGroup, "span 2, growx, gaptop " + (first ? 0 : px(10)) + ", gapbottom " + px(2)); //$NON-NLS-1$ //$NON-NLS-2$
			first = false;

			List<MenuModifier> modifiers = new ArrayList<MenuModifier>(modifierSet);
			Collections.sort(modifiers, new Comparator<MenuModifier>() {
				@Override
				public int compare(MenuModifier a, MenuModifier b) {
					return a.getSortOrder() - b.getSortOrder();
				}
			});

			for (final MenuModifier modifier : modifiers) {
				modifier.setMenuItemModifierGroup(itemGroup);

				final ToggleSwitchButton sw = new ToggleSwitchButton();
				sw.setSelected(ticketItem.findTicketItemModifierFor(modifier) != null);
				sw.addActionListener(new ActionListener() {
					@Override
					public void actionPerformed(ActionEvent e) {
						onSwitch(modifier, sw);
					}
				});
				switches.put(modifier, sw);

				// The whole name is a touch target too, not just the small switch
				JLabel lblName = new JLabel(modifier.getDisplayName());
				lblName.setFont(nameFont);
				lblName.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
				lblName.addMouseListener(new MouseAdapter() {
					@Override
					public void mouseClicked(MouseEvent e) {
						sw.doClick();
					}
				});

				list.add(lblName, "h " + px(32) + "!"); //$NON-NLS-1$ //$NON-NLS-2$
				list.add(sw, "aligny center"); //$NON-NLS-1$
			}
		}

		JScrollPane scroll = new JScrollPane(list);
		scroll.setBorder(null);
		scroll.getVerticalScrollBar().setUnitIncrement(px(24));
		content.add(scroll, BorderLayout.CENTER);

		content.add(createBottomPanel(), BorderLayout.SOUTH);
		setContentPane(content);

		pack();
		Dimension window = Application.getPosWindow().getSize();
		int width = Math.min(px(460), window.width - 40);
		int height = Math.min(Math.max(getHeight(), px(300)), (int) (window.height * 0.85));
		setSize(width, height);
	}

	private JPanel createBottomPanel() {
		JPanel bottom = new JPanel(new MigLayout("fillx, ins 0, wrap 1", "[grow,fill]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$

		taSummary.setEditable(false);
		taSummary.setFocusable(false);
		taSummary.setLineWrap(true);
		taSummary.setWrapStyleWord(true);
		taSummary.setRows(2);
		taSummary.setFont(getFont().deriveFont(Font.PLAIN, (float) px(13)));
		taSummary.setBackground(new Color(0xF4F7FB));
		taSummary.setBorder(new EmptyBorder(px(6), px(8), px(6), px(8)));
		bottom.add(taSummary);

		lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, (float) px(14)));
		lblTotal.setHorizontalAlignment(JLabel.RIGHT);
		bottom.add(lblTotal);

		PosButton btnCancel = new PosButton(POSConstants.CANCEL.toUpperCase());
		btnCancel.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				setCanceled(true);
				dispose();
			}
		});
		PosButton btnDone = new PosButton("DONE"); //$NON-NLS-1$
		btnDone.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				doDone();
			}
		});

		JPanel buttons = new JPanel(new MigLayout("ins 0, fillx", "[grow,fill]" + px(8) + "[grow,fill]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$
		buttons.add(btnCancel, "h " + px(46) + "!"); //$NON-NLS-1$ //$NON-NLS-2$
		buttons.add(btnDone, "h " + px(46) + "!"); //$NON-NLS-1$ //$NON-NLS-2$
		bottom.add(buttons, "gaptop " + px(4)); //$NON-NLS-1$
		return bottom;
	}

	private static String describeLimits(MenuItemModifierGroup itemGroup) {
		int min = itemGroup.getMinQuantity();
		int max = Math.max(itemGroup.getMaxQuantity(), min);
		if (min > 0 && min == max) {
			return "(choose " + min + ")"; //$NON-NLS-1$ //$NON-NLS-2$
		}
		if (min > 0) {
			return "(choose " + min + "-" + max + ")"; //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		}
		return max > 0 ? "(optional, up to " + max + ")" : "(optional)"; //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
	}

	private void onSwitch(MenuModifier modifier, ToggleSwitchButton sw) {
		MenuItemModifierGroup itemGroup = modifier.getMenuItemModifierGroup();
		if (sw.isSelected()) {
			int max = Math.max(itemGroup.getMaxQuantity(), itemGroup.getMinQuantity());
			if (max > 0 && ticketItem.countModifierFromGroup(itemGroup) >= max) {
				if (max == 1 && removeOtherFromGroup(itemGroup, modifier)) {
					// single-choice group: switching one on switches the other off
				}
				else {
					sw.setSelected(false);
					POSMessageDialog.showError(this, "You can select at most " + max + " from " //$NON-NLS-1$ //$NON-NLS-2$
							+ itemGroup.getModifierGroup().getDisplayName());
					return;
				}
			}
			OrderType type = ticketItem.getTicket().getOrderType();
			ticketItem.addTicketItemModifier(modifier, TicketItemModifier.NORMAL_MODIFIER, type, defaultMultiplier);
		}
		else {
			TicketItemModifier existing = ticketItem.findTicketItemModifierFor(modifier);
			if (existing != null) {
				if (existing.isPrintedToKitchen()) {
					sw.setSelected(true);
					POSMessageDialog.showError(this, "Already sent to kitchen, cannot remove"); //$NON-NLS-1$
					return;
				}
				ticketItem.deleteTicketItemModifier(existing);
			}
		}
		updateSummary();
	}

	/** For single-choice groups: removes the currently selected modifier so another can be chosen. */
	private boolean removeOtherFromGroup(MenuItemModifierGroup itemGroup, MenuModifier keep) {
		for (Map.Entry<MenuModifier, ToggleSwitchButton> entry : switches.entrySet()) {
			MenuModifier other = entry.getKey();
			if (other == keep || other.getMenuItemModifierGroup() != itemGroup) {
				continue;
			}
			TicketItemModifier existing = ticketItem.findTicketItemModifierFor(other);
			if (existing != null) {
				if (existing.isPrintedToKitchen()) {
					return false;
				}
				ticketItem.deleteTicketItemModifier(existing);
				entry.getValue().setSelected(false);
				return true;
			}
		}
		return false;
	}

	/** "Provolone (+0.50), Omelette, Extra Hot" and the item total. */
	private void updateSummary() {
		ticketItem.calculatePrice();

		StringBuilder sb = new StringBuilder();
		for (MenuModifier modifier : switches.keySet()) {
			TicketItemModifier tim = ticketItem.findTicketItemModifierFor(modifier);
			if (tim == null) {
				continue;
			}
			if (sb.length() > 0) {
				sb.append(", "); //$NON-NLS-1$
			}
			if (tim.getItemCount() > 1) {
				sb.append(tim.getItemCount()).append("x "); //$NON-NLS-1$
			}
			sb.append(modifier.getDisplayName());
			double price = tim.getUnitPrice() == null ? 0 : tim.getUnitPrice() * tim.getItemCount();
			if (price > 0) {
				sb.append(" (+").append(NumberUtil.formatNumber(price)).append(")"); //$NON-NLS-1$ //$NON-NLS-2$
			}
		}
		taSummary.setText(sb.length() == 0 ? "No modifiers selected" : sb.toString()); //$NON-NLS-1$
		taSummary.setForeground(sb.length() == 0 ? Color.GRAY : new Color(0x1E2D3D));

		Double subtotal = ticketItem.getSubtotalAmount();
		lblTotal.setText(ticketItem.getName() + "  " + CurrencyUtil.getCurrencySymbol() //$NON-NLS-1$
				+ NumberUtil.formatNumber(subtotal == null ? 0.0 : subtotal));
	}

	private void doDone() {
		for (MenuItemModifierGroup itemGroup : groups) {
			Set<MenuModifier> modifiers = itemGroup.getModifierGroup().getModifiers();
			if (modifiers == null || modifiers.isEmpty()) {
				continue;
			}
			if (!ticketItem.requiredModifiersAdded(itemGroup)) {
				POSMessageDialog.showError(this, "Please select at least " + itemGroup.getMinQuantity() + " from " //$NON-NLS-1$ //$NON-NLS-2$
						+ itemGroup.getModifierGroup().getDisplayName());
				return;
			}
		}
		setCanceled(false);
		dispose();
	}

	private static int px(int size) {
		double byScreen = Math.max(1.0, Toolkit.getDefaultToolkit().getScreenSize().height / 1000.0);
		return (int) Math.round(size * Math.max(PosUIManager.getScreenScaleFactor(), byScreen));
	}
}
