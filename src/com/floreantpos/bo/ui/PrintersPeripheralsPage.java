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
package com.floreantpos.bo.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;

import com.floreantpos.config.TerminalConfig;
import com.floreantpos.config.ui.ConfigurationView;
import com.floreantpos.config.ui.PeripheralConfigurationView;
import com.floreantpos.config.ui.PrintConfigurationView;
import com.floreantpos.extension.ExtensionManager;
import com.floreantpos.extension.OrderServiceExtension;
import com.floreantpos.ui.dialog.POSMessageDialog;
import com.floreantpos.util.POSUtil;

import net.miginfocom.swing.MigLayout;

/**
 * Back Office page "Printers &amp; Peripherals": every printer and device setting of this terminal in one place. The
 * Back Office sidebar lists the sections (Printers, Receipt Print, Kitchen Print, Kitchen Routing, Kitchen Display,
 * Cash Drawer, Customer Display, Scale &amp; Caller ID); the page shows the chosen one. One Save covers all sections.
 * Plugins add their own sections with {@link #registerTab}.
 */
public class PrintersPeripheralsPage extends JPanel {
	public static final String TITLE = "Printers & Peripherals";

	public static final String PRINTERS = "Printers";
	public static final String ROUTING = "Kitchen Routing";
	public static final String KITCHEN_DISPLAY = "Kitchen Display";
	public static final String CASH_DRAWER = "Cash Drawer";
	public static final String CUSTOMER_DISPLAY = "Customer Display";
	public static final String SCALE_CALLER_ID = "Scale & Caller ID";

	private static final Color LINE = new Color(0xDD, 0xE1, 0xE6);
	private static final Color PAGE = new Color(0xF4, 0xF5, 0xF7);

	/** A plugin tab. */
	private static final class PluginTab {
		final String title;
		final int order;
		final SettingsPage.ConfigurationViewFactory factory;

		PluginTab(String title, int order, SettingsPage.ConfigurationViewFactory factory) {
			this.title = title;
			this.order = order;
			this.factory = factory;
		}
	}

	private static final Map<String, PluginTab> pluginTabs = new LinkedHashMap<String, PluginTab>();

	/**
	 * Adds a plugin tab. Call from the plugin's initBackoffice(). Order: Printers 10, then 20 and 30 for the receipt
	 * and kitchen print plugins, Kitchen Routing 40, Kitchen Display 50, Cash Drawer 60, Customer Display 70, Scale 80.
	 */
	public static synchronized void registerTab(String title, int order, SettingsPage.ConfigurationViewFactory factory) {
		pluginTabs.put(title, new PluginTab(title, order, factory));
	}

	private static final java.util.Set<String> hiddenTabs = new java.util.HashSet<String>();

	/**
	 * Hides a built-in section that a plugin replaces (for example {@link #ROUTING} when a kitchen print plugin
	 * manages printer groups on its own page). Call from the plugin's initBackoffice().
	 */
	public static synchronized void hideBuiltInTab(String title) {
		hiddenTabs.add(title);
	}

	/** Tab titles in display order (also the sidebar items). */
	public static synchronized List<String> tabTitles() {
		List<Object[]> all = new ArrayList<Object[]>();
		all.add(new Object[] { PRINTERS, 10 });
		all.add(new Object[] { ROUTING, 40 });
		all.add(new Object[] { KITCHEN_DISPLAY, 50 });
		all.add(new Object[] { CASH_DRAWER, 60 });
		all.add(new Object[] { CUSTOMER_DISPLAY, 70 });
		if (hasScaleOrCallerId()) {
			all.add(new Object[] { SCALE_CALLER_ID, 80 });
		}
		for (PluginTab tab : pluginTabs.values()) {
			all.add(new Object[] { tab.title, tab.order });
		}
		Collections.sort(all, new Comparator<Object[]>() {
			public int compare(Object[] a, Object[] b) {
				return (Integer) a[1] - (Integer) b[1];
			}
		});
		List<String> titles = new ArrayList<String>();
		for (Object[] o : all) {
			if (!hiddenTabs.contains(o[0]) || pluginTabs.containsKey(o[0])) {
				titles.add((String) o[0]);
			}
		}
		return titles;
	}

	private static boolean hasScaleOrCallerId() {
		return "cas10".equals(TerminalConfig.getScaleActivationValue()) || ExtensionManager.getPlugin(OrderServiceExtension.class) != null;
	}

	// ---- the page

	private final java.awt.CardLayout cards = new java.awt.CardLayout();
	private final JPanel content = new JPanel(cards);
	private final List<String> shown = new ArrayList<String>();
	private final JLabel lblTitle = new JLabel(" ");
	private final JLabel lblStatus = new JLabel(" ");
	private final PrintConfigurationView printView = new PrintConfigurationView();
	private final PeripheralConfigurationView deviceView = new PeripheralConfigurationView();
	private final List<ConfigurationView> pluginViews = new ArrayList<ConfigurationView>();

	public PrintersPeripheralsPage() throws Exception {
		super(new BorderLayout());

		JLabel lblPath = new JLabel(TITLE.toUpperCase());
		lblPath.setForeground(new Color(0x80, 0x86, 0x8F));
		lblPath.setFont(lblPath.getFont().deriveFont(Font.BOLD, lblPath.getFont().getSize2D() - 2f));
		lblTitle.setFont(lblTitle.getFont().deriveFont(Font.BOLD, lblTitle.getFont().getSize2D() + 6f));
		lblStatus.setForeground(new Color(0x66, 0x66, 0x66));
		JButton btnRevert = new JButton("Revert");
		btnRevert.setToolTipText("Undo the changes that were not saved");
		JButton btnSave = new JButton("Save");
		btnSave.setFont(btnSave.getFont().deriveFont(Font.BOLD));
		btnSave.setToolTipText("Save the changes of every section");
		JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		actions.setOpaque(false);
		actions.add(lblStatus);
		actions.add(btnRevert);
		actions.add(btnSave);
		JPanel titles = new JPanel(new MigLayout("wrap 1, insets 0, gapy 0"));
		titles.setOpaque(false);
		titles.add(lblPath);
		titles.add(lblTitle);
		JPanel header = new JPanel(new BorderLayout());
		header.setBackground(Color.WHITE);
		header.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE), BorderFactory.createEmptyBorder(10, 18, 10, 14)));
		header.add(titles, BorderLayout.WEST);
		header.add(actions, BorderLayout.EAST);
		add(header, BorderLayout.NORTH);
		content.setBackground(PAGE);
		add(content, BorderLayout.CENTER);

		printView.initialize();
		deviceView.initialize();

		for (String title : tabTitles()) {
			Component content = builtInTab(title);
			if (content == null) {
				PluginTab pluginTab = pluginTabs.get(title);
				if (pluginTab == null) {
					continue;
				}
				try {
					ConfigurationView view = pluginTab.factory.create();
					view.initialize();
					pluginViews.add(view);
					content = view;
				} catch (Exception e) {
					content = new JLabel("  Could not open " + title + ": " + e.getMessage());
				}
			}
			this.content.add(content, title);
			shown.add(title);
		}
		if (!shown.isEmpty()) {
			selectTab(shown.get(0));
		}

		btnSave.addActionListener(e -> save());
		btnRevert.addActionListener(e -> revert());
	}

	private Component builtInTab(String title) {
		if (PRINTERS.equals(title)) {
			return wrap("The printers of this terminal: receipt printer, report printer and the kitchen printers (stations).",
					printView.getPrintersPanel());
		}
		if (ROUTING.equals(title)) {
			return wrap("Which items go to which kitchen printer: printer groups, used by menu items and categories.", printView.getRoutingPanel());
		}
		if (KITCHEN_DISPLAY.equals(title)) {
			return wrap("Order timer colours on the kitchen display, and its button on the login screen.", printView.getKitchenDisplayPanel());
		}
		if (CASH_DRAWER.equals(title)) {
			return wrap("How the cash drawer is connected and opened.", deviceView.getCashDrawerPanel());
		}
		if (CUSTOMER_DISPLAY.equals(title)) {
			return wrap("The pole display facing the customer.", deviceView.getCustomerDisplayPanel());
		}
		if (SCALE_CALLER_ID.equals(title)) {
			JPanel both = new JPanel(new MigLayout("wrap 1, insets 0", "[grow,fill]"));
			if (deviceView.getScalePanel() != null) {
				both.add(untitled(deviceView.getScalePanel(), "Scale"));
			}
			if (deviceView.getCallerIdPanel() != null) {
				both.add(untitled(deviceView.getCallerIdPanel(), "Caller ID"));
			}
			return wrap("Weighing scale and caller ID devices.", both);
		}
		return null;
	}

	/** A built-in part, without its old box title (the page title says it), in a white card under a one-line explanation. */
	private static Component wrap(String help, JComponent part) {
		JPanel card = new JPanel(new MigLayout("wrap 1, insets 16 18 16 18", "[grow,fill]", "[][grow,fill]"));
		card.setBackground(Color.WHITE);
		card.setBorder(BorderFactory.createLineBorder(LINE));
		JLabel lblHelp = new JLabel(help);
		lblHelp.setForeground(new Color(0x66, 0x66, 0x66));
		card.add(lblHelp, "gapbottom 10");
		card.add(untitled(part, null));
		whiten(part);
		JPanel p = new JPanel(new MigLayout("insets 16 18 16 18", "[grow,fill]", "[grow,fill]"));
		p.setBackground(PAGE);
		p.add(card);
		JScrollPane scroll = new JScrollPane(p);
		scroll.setBorder(null);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		return scroll;
	}

	/** Plain panels inside a card take the card colour (tables, fields and buttons keep theirs). */
	private static void whiten(Component c) {
		if (c instanceof JPanel) {
			((JPanel) c).setBackground(Color.WHITE);
			for (Component child : ((JPanel) c).getComponents()) {
				whiten(child);
			}
		}
		else if (c instanceof javax.swing.JCheckBox || c instanceof javax.swing.JRadioButton) {
			((JComponent) c).setOpaque(false);
		}
	}

	private static JComponent untitled(JComponent part, String keepTitle) {
		if (keepTitle == null) {
			part.setBorder(BorderFactory.createEmptyBorder());
		}
		else {
			part.setBorder(BorderFactory.createTitledBorder(keepTitle));
		}
		return part;
	}

	private void save() {
		try {
			List<ConfigurationView> all = new ArrayList<ConfigurationView>();
			all.add(printView);
			all.add(deviceView);
			all.addAll(pluginViews);
			for (ConfigurationView view : all) {
				if (view.isInitialized() && !view.save()) {
					return; // the view told the user what to fix
				}
			}
			lblStatus.setText("✓ Saved at " + new SimpleDateFormat("h:mm a").format(new Date())
					+ "  -  cash drawer, display and scale changes apply after restarting the POS");
			lblStatus.setForeground(new Color(0x1E, 0x8E, 0x3E));
		} catch (Exception e) {
			POSMessageDialog.showError(this, "Could not save: " + e.getMessage(), e);
		}
	}

	private void revert() {
		try {
			printView.initialize();
			deviceView.initialize();
			for (ConfigurationView view : pluginViews) {
				view.initialize();
			}
			lblStatus.setText("Changes undone");
			lblStatus.setForeground(new Color(0x66, 0x66, 0x66));
		} catch (Exception e) {
			POSMessageDialog.showError(this, "Could not reload: " + e.getMessage(), e);
		}
	}

	private void selectTab(String title) {
		if (title == null || !shown.contains(title)) {
			return;
		}
		cards.show(content, title);
		lblTitle.setText(title);
	}

	/** Opens the page in the Back Office content area (or brings it to front) on the given tab. */
	public static void open(String tabTitle) {
		BackOfficeWindow window = POSUtil.getBackOfficeWindow();
		if (window == null) {
			return;
		}
		JTabbedPane content = window.getTabbedPane();
		int index = content.indexOfTab(TITLE);
		PrintersPeripheralsPage page;
		if (index == -1) {
			try {
				page = new PrintersPeripheralsPage();
			} catch (Exception e) {
				POSMessageDialog.showError(window, "Could not open " + TITLE + ": " + e.getMessage(), e);
				return;
			}
			content.addTab(TITLE, page);
			index = content.indexOfTab(TITLE);
		}
		page = (PrintersPeripheralsPage) content.getComponentAt(index);
		content.setSelectedIndex(index);
		page.selectTab(tabTitle);
	}
}
