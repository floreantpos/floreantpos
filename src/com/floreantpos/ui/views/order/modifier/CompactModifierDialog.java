package com.floreantpos.ui.views.order.modifier;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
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

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

import net.miginfocom.swing.MigLayout;

import com.floreantpos.main.Application;
import com.floreantpos.model.MenuItemModifierGroup;
import com.floreantpos.model.MenuModifier;
import com.floreantpos.model.ModifierGroup;
import com.floreantpos.model.Multiplier;
import com.floreantpos.model.OrderType;
import com.floreantpos.model.TicketItem;
import com.floreantpos.model.TicketItemModifier;
import com.floreantpos.model.dao.MultiplierDAO;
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

	// Palette
	private static final Color BG = Color.WHITE;
	private static final Color BORDER = new Color(0xD5DCE4);
	private static final Color DIVIDER = new Color(0xEEF1F4);
	private static final Color HOVER = new Color(0xF5F8FB);
	private static final Color TEXT = new Color(0x263238);
	private static final Color TEXT_MUTED = new Color(0x78909C);
	private static final Color GROUP_TEXT = new Color(0x546E7A);
	private static final Color CHIP_BG = new Color(0xEEF1F6);
	private static final Color CHIP_OK_BG = new Color(0xE8F5E9);
	private static final Color CHIP_OK_TEXT = new Color(0x2E7D32);
	private static final Color CHIP_REQ_BG = new Color(0xFFF3E0);
	private static final Color CHIP_REQ_TEXT = new Color(0xE65100);
	private static final Color PRIMARY = new Color(0xF57C00);
	private static final Color FOOTER_BG = new Color(0xF7F9FB);

	private final ModifierSelectionModel model;
	private final TicketItem ticketItem;
	private final Multiplier defaultMultiplier;
	private final List<MenuItemModifierGroup> groups = new ArrayList<MenuItemModifierGroup>();
	private final Map<MenuModifier, ToggleSwitchButton> switches = new LinkedHashMap<MenuModifier, ToggleSwitchButton>();
	private final Map<MenuItemModifierGroup, JLabel> groupChips = new LinkedHashMap<MenuItemModifierGroup, JLabel>();
	private final JTextArea taSummary = new JTextArea();
	private final JLabel lblTotal = new JLabel();

	private final String fontFamily;

	public CompactModifierDialog(ModifierSelectionModel model) {
		super(Application.getPosWindow(), "Modifiers / Options", true); //$NON-NLS-1$
		this.model = model;
		this.ticketItem = model.getTicketItem();
		this.defaultMultiplier = findDefaultMultiplier();
		Font base = UIManager.getFont("Label.font"); //$NON-NLS-1$
		this.fontFamily = base != null ? base.getFamily() : Font.SANS_SERIF;
		setUndecorated(true);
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

	// ── Layout ─────────────────────────────────────────────────────────────

	private void createUI() {
		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(BG);
		root.setBorder(BorderFactory.createLineBorder(BORDER));

		root.add(createHeader(), BorderLayout.NORTH);
		root.add(createBody(), BorderLayout.CENTER);
		root.add(createFooter(), BorderLayout.SOUTH);
		setContentPane(root);

		pack();
		Dimension window = Application.getPosWindow().getSize();
		int width = Math.min(s(400), window.width - 40);
		int height = Math.max(s(260), Math.min(getPreferredSize().height, (int) (window.height * 0.8)));
		setSize(width, height);
	}

	private JComponent createHeader() {
		JPanel header = new JPanel(new MigLayout("ins " + s(14) + " " + s(16) + " " + s(12) + " " + s(16) + ", gap 0, wrap 1", "[grow,fill]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$ //$NON-NLS-5$ //$NON-NLS-6$
		header.setBackground(BG);
		header.setBorder(new MatteBorder(0, 0, 1, 0, DIVIDER));

		JLabel lblItem = new JLabel(model.getMenuItem().getDisplayName());
		lblItem.setFont(font(Font.BOLD, 15));
		lblItem.setForeground(TEXT);
		header.add(lblItem);

		JLabel lblSub = new JLabel("Modifiers / Options"); //$NON-NLS-1$
		lblSub.setFont(font(Font.PLAIN, 12));
		lblSub.setForeground(TEXT_MUTED);
		header.add(lblSub, "gaptop " + s(2)); //$NON-NLS-1$
		return header;
	}

	private JComponent createBody() {
		JPanel list = new JPanel(new MigLayout("fillx, wrap 1, ins " + s(4) + " " + s(16) + " " + s(10) + " " + s(16) + ", gap 0", "[grow,fill]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$ //$NON-NLS-5$ //$NON-NLS-6$
		list.setBackground(BG);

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

		for (MenuItemModifierGroup itemGroup : groups) {
			ModifierGroup group = itemGroup.getModifierGroup();
			Set<MenuModifier> modifierSet = group.getModifiers();
			if (modifierSet == null || modifierSet.isEmpty()) {
				continue;
			}
			group.setMenuItemModifierGroup(itemGroup);
			list.add(createGroupHeader(itemGroup), "gaptop " + s(12) + ", gapbottom " + s(2)); //$NON-NLS-1$ //$NON-NLS-2$

			List<MenuModifier> modifiers = new ArrayList<MenuModifier>(modifierSet);
			Collections.sort(modifiers, new Comparator<MenuModifier>() {
				@Override
				public int compare(MenuModifier a, MenuModifier b) {
					return a.getSortOrder() - b.getSortOrder();
				}
			});
			for (int i = 0; i < modifiers.size(); i++) {
				MenuModifier modifier = modifiers.get(i);
				modifier.setMenuItemModifierGroup(itemGroup);
				list.add(createModifierRow(modifier, i < modifiers.size() - 1));
			}
		}

		JScrollPane scroll = new JScrollPane(list);
		scroll.setBorder(null);
		scroll.getViewport().setBackground(BG);
		scroll.getVerticalScrollBar().setUnitIncrement(s(20));
		scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		return scroll;
	}

	private JComponent createGroupHeader(MenuItemModifierGroup itemGroup) {
		JPanel p = new JPanel(new MigLayout("ins 0, fillx, gap 0", "[grow][]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		p.setOpaque(false);

		JLabel lblGroup = new JLabel(itemGroup.getModifierGroup().getDisplayName().toUpperCase());
		lblGroup.setFont(font(Font.BOLD, 11));
		lblGroup.setForeground(GROUP_TEXT);
		p.add(lblGroup);

		JLabel chip = new ChipLabel();
		chip.setFont(font(Font.BOLD, 10));
		groupChips.put(itemGroup, chip);
		p.add(chip);
		return p;
	}

	private JComponent createModifierRow(MenuModifier modifier, boolean divider) {
		final JPanel row = new JPanel(new MigLayout("ins 0 " + s(6) + " 0 " + s(4) + ", fillx", "[grow][]", "[" + s(36) + "!]")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$ //$NON-NLS-5$ //$NON-NLS-6$ //$NON-NLS-7$
		row.setBackground(BG);
		if (divider) {
			row.setBorder(new MatteBorder(0, 0, 1, 0, DIVIDER));
		}
		row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

		JLabel lblName = new JLabel(modifier.getDisplayName());
		lblName.setFont(font(Font.PLAIN, 13));
		lblName.setForeground(TEXT);
		row.add(lblName, "aligny center"); //$NON-NLS-1$

		final ToggleSwitchButton sw = new ToggleSwitchButton();
		sw.setSelected(ticketItem.findTicketItemModifierFor(modifier) != null);
		final MenuModifier m = modifier;
		sw.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				onSwitch(m, sw);
			}
		});
		switches.put(modifier, sw);
		row.add(sw, "aligny center"); //$NON-NLS-1$

		// The whole row is a touch target, not just the small switch
		row.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				sw.doClick();
			}

			@Override
			public void mouseEntered(MouseEvent e) {
				row.setBackground(HOVER);
			}

			@Override
			public void mouseExited(MouseEvent e) {
				row.setBackground(BG);
			}
		});
		return row;
	}

	private JComponent createFooter() {
		JPanel footer = new JPanel(new MigLayout("fillx, wrap 1, ins " + s(10) + " " + s(16) + " " + s(14) + " " + s(16) + ", gap 0", "[grow,fill]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$ //$NON-NLS-5$ //$NON-NLS-6$
		footer.setBackground(FOOTER_BG);
		footer.setBorder(new MatteBorder(1, 0, 0, 0, DIVIDER));

		JLabel lblSelected = new JLabel("SELECTED"); //$NON-NLS-1$
		lblSelected.setFont(font(Font.BOLD, 10));
		lblSelected.setForeground(TEXT_MUTED);

		lblTotal.setFont(font(Font.BOLD, 13));
		lblTotal.setForeground(TEXT);

		JPanel top = new JPanel(new MigLayout("ins 0, fillx, gap 0", "[grow][]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		top.setOpaque(false);
		top.add(lblSelected, "aligny bottom"); //$NON-NLS-1$
		top.add(lblTotal, "aligny bottom"); //$NON-NLS-1$
		footer.add(top);

		taSummary.setEditable(false);
		taSummary.setFocusable(false);
		taSummary.setOpaque(false);
		taSummary.setLineWrap(true);
		taSummary.setWrapStyleWord(true);
		taSummary.setFont(font(Font.PLAIN, 12));
		taSummary.setBorder(null);
		footer.add(taSummary, "gaptop " + s(4) + ", wmin 0"); //$NON-NLS-1$ //$NON-NLS-2$

		FlatButton btnCancel = new FlatButton("Cancel", false); //$NON-NLS-1$
		btnCancel.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				setCanceled(true);
				dispose();
			}
		});
		FlatButton btnDone = new FlatButton("Done", true); //$NON-NLS-1$
		btnDone.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				doDone();
			}
		});

		JPanel buttons = new JPanel(new MigLayout("ins 0, fillx, gap " + s(8), "[grow,fill][grow,fill]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$
		buttons.setOpaque(false);
		buttons.add(btnCancel, "h " + s(40) + "!"); //$NON-NLS-1$ //$NON-NLS-2$
		buttons.add(btnDone, "h " + s(40) + "!"); //$NON-NLS-1$ //$NON-NLS-2$
		footer.add(buttons, "gaptop " + s(12)); //$NON-NLS-1$
		return footer;
	}

	// ── Behaviour ──────────────────────────────────────────────────────────

	private static String describeLimits(MenuItemModifierGroup itemGroup) {
		int min = itemGroup.getMinQuantity();
		int max = Math.max(itemGroup.getMaxQuantity(), min);
		if (min > 0 && min == max) {
			return "Choose " + min; //$NON-NLS-1$
		}
		if (min > 0) {
			return "Choose " + min + "–" + max; //$NON-NLS-1$ //$NON-NLS-2$
		}
		return max > 0 ? "Optional · up to " + max : "Optional"; //$NON-NLS-1$ //$NON-NLS-2$
	}

	private void onSwitch(MenuModifier modifier, ToggleSwitchButton sw) {
		MenuItemModifierGroup itemGroup = modifier.getMenuItemModifierGroup();
		if (sw.isSelected()) {
			int max = Math.max(itemGroup.getMaxQuantity(), itemGroup.getMinQuantity());
			if (max > 0 && ticketItem.countModifierFromGroup(itemGroup) >= max) {
				// single-choice group: switching one on switches the other off
				if (!(max == 1 && removeOtherFromGroup(itemGroup, modifier))) {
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

	/** "Provolone (+0.50), Omelette, Extra Hot", the item total, and the per-group chips. */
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
		boolean none = sb.length() == 0;
		taSummary.setText(none ? "Nothing selected yet" : sb.toString()); //$NON-NLS-1$
		taSummary.setForeground(none ? TEXT_MUTED : TEXT);

		Double subtotal = ticketItem.getSubtotalAmount();
		lblTotal.setText(CurrencyUtil.getCurrencySymbol() + NumberUtil.formatNumber(subtotal == null ? 0.0 : subtotal));

		for (Map.Entry<MenuItemModifierGroup, JLabel> entry : groupChips.entrySet()) {
			MenuItemModifierGroup itemGroup = entry.getKey();
			JLabel chip = entry.getValue();
			int count = ticketItem.countModifierFromGroup(itemGroup);
			boolean required = itemGroup.getMinQuantity() > 0;
			if (required && count >= itemGroup.getMinQuantity()) {
				chip.setText(describeLimits(itemGroup));
				chip.setIcon(new com.floreantpos.swing.CheckMarkIcon(s(11), CHIP_OK_TEXT)); // painted: fonts may lack ✓
				chip.setIconTextGap(s(3));
				chip.setBackground(CHIP_OK_BG);
				chip.setForeground(CHIP_OK_TEXT);
			}
			else if (required) {
				chip.setIcon(null);
				chip.setText(describeLimits(itemGroup));
				chip.setBackground(CHIP_REQ_BG);
				chip.setForeground(CHIP_REQ_TEXT);
			}
			else {
				chip.setIcon(null);
				chip.setText(describeLimits(itemGroup));
				chip.setBackground(CHIP_BG);
				chip.setForeground(GROUP_TEXT);
			}
		}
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

	// ── Helpers ────────────────────────────────────────────────────────────

	/** Sizes follow only the terminal's configured scale factor (Back Office), not screen resolution. */
	private static int s(int size) {
		return Math.max(1, (int) Math.round(size * PosUIManager.getScreenScaleFactor()));
	}

	private Font font(int style, int size) {
		return new Font(fontFamily, style, s(size));
	}

	/** Small rounded label used for "Choose 1" / "Optional" chips. */
	private static class ChipLabel extends JLabel {
		ChipLabel() {
			setOpaque(false);
			setBorder(new EmptyBorder(s(2), s(8), s(2), s(8)));
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(getBackground());
			g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
			g2.dispose();
			super.paintComponent(g);
		}
	}

	/** Flat rounded button: filled orange for the primary action, outlined for the secondary. */
	private class FlatButton extends JButton {
		private final boolean primary;

		FlatButton(String text, boolean primary) {
			super(text);
			this.primary = primary;
			setFont(font(Font.BOLD, 13));
			setForeground(primary ? Color.WHITE : new Color(0x455A64));
			setContentAreaFilled(false);
			setBorderPainted(false);
			setFocusPainted(false);
			setFocusable(false);
			setOpaque(false);
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			int arc = s(10);
			boolean down = getModel().isPressed();
			boolean over = getModel().isRollover();
			if (primary) {
				Color c = down ? PRIMARY.darker() : over ? new Color(0xFB8C00) : PRIMARY;
				g2.setColor(c);
				g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
			}
			else {
				g2.setColor(down ? new Color(0xE3E8EE) : over ? new Color(0xF0F3F6) : Color.WHITE);
				g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
				g2.setColor(new Color(0xCFD8DC));
				g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
			}
			g2.dispose();
			super.paintComponent(g);
		}
	}
}
