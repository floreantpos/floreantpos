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
package com.floreantpos.config.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.text.JTextComponent;

import com.floreantpos.Messages;
import com.floreantpos.POSConstants;
import com.floreantpos.PosException;
import com.floreantpos.bo.ui.BackOfficeWindow;
import com.floreantpos.bo.ui.UnsavedChangesGuard;
import com.floreantpos.extension.ExtensionManager;
import com.floreantpos.extension.FloreantPlugin;
import com.floreantpos.extension.TicketImportPlugin;
import com.floreantpos.ui.dialog.POSMessageDialog;
import com.floreantpos.util.POSUtil;

import net.miginfocom.swing.MigLayout;

/**
 * Back Office > Administration > Configuration, shown in the Back Office content area (it used to be a pop-up dialog).
 * Same tabs as before: each loads when first opened, Save saves every opened tab and then shows the restart notice,
 * Revert reopens the page with the saved values. Plugins still add their tabs through
 * {@link FloreantPlugin#initConfigurationView(javax.swing.JDialog)}: they get a {@link ConfigurationDialog} whose
 * addView puts the tab on this page.
 * <p>
 * Unsaved changes: the values of every field of a tab are remembered when the tab loads and after Save. Leaving the
 * page (another sidebar item, another Back Office tab, the tab's close button, closing Back Office) with different
 * values asks Save / Don't Save / Cancel.
 */
public class ConfigurationPage extends JPanel implements ChangeListener, UnsavedChangesGuard {
	public static final String TITLE = Messages.getString("CONFIGURATION_WINDOW_TITLE"); //$NON-NLS-1$

	private static final Color LINE = new Color(0xDD, 0xE1, 0xE6);

	private final JTabbedPane tabbedPane = new JTabbedPane();
	private final List<ConfigurationView> views = new ArrayList<ConfigurationView>();
	private final JLabel lblStatus = new JLabel(" "); //$NON-NLS-1$
	/** Field values of each loaded tab as last loaded or saved. */
	private final Map<ConfigurationView, List<Object>> savedValues = new IdentityHashMap<ConfigurationView, List<Object>>();
	/** Set once the page is closed, discarded or replaced: it asks nothing any more. */
	private boolean closed;
	private boolean asking;
	private boolean wasShown;
	private JTabbedPane backOfficeTabs;
	/** Leaving the page by selecting another Back Office tab (multi-tab mode). */
	private final ChangeListener backOfficeTabListener = e -> backOfficeTabChanged();

	public ConfigurationPage() {
		super(new BorderLayout());

		JLabel lblPath = new JLabel("ADMINISTRATION"); //$NON-NLS-1$
		lblPath.setForeground(new Color(0x80, 0x86, 0x8F));
		lblPath.setFont(lblPath.getFont().deriveFont(Font.BOLD, lblPath.getFont().getSize2D() - 2f));
		JLabel lblTitle = new JLabel(TITLE);
		lblTitle.setFont(lblTitle.getFont().deriveFont(Font.BOLD, lblTitle.getFont().getSize2D() + 6f));
		lblStatus.setForeground(new Color(0x66, 0x66, 0x66));
		JButton btnRevert = new JButton("Revert"); //$NON-NLS-1$
		btnRevert.setToolTipText("Undo the changes that were not saved"); //$NON-NLS-1$
		JButton btnSave = new JButton("Save"); //$NON-NLS-1$
		btnSave.setFont(btnSave.getFont().deriveFont(Font.BOLD));
		btnSave.setToolTipText("Save the changes of every tab"); //$NON-NLS-1$
		JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		actions.setOpaque(false);
		actions.add(lblStatus);
		actions.add(btnRevert);
		actions.add(btnSave);
		JPanel titles = new JPanel(new MigLayout("wrap 1, insets 0, gapy 0")); //$NON-NLS-1$
		titles.setOpaque(false);
		titles.add(lblPath);
		titles.add(lblTitle);
		JPanel header = new JPanel(new BorderLayout());
		header.setBackground(Color.WHITE);
		header.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE),
				BorderFactory.createEmptyBorder(10, 18, 10, 14)));
		header.add(titles, BorderLayout.WEST);
		header.add(actions, BorderLayout.EAST);
		add(header, BorderLayout.NORTH);

		JPanel body = new JPanel(new MigLayout("fill, insets 10 12 10 12", "[grow,fill]", "[grow,fill]")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		body.add(tabbedPane);
		add(body, BorderLayout.CENTER);

		tabbedPane.addChangeListener(this);
		addView(new RestaurantConfigurationView());
		addView(new TerminalConfigurationView());
		// printers and peripherals: Back Office > Printers & Peripherals
		addView(new CardConfigurationView());
		addView(new DatabaseConfigurationView());
		addView(new TaxConfigurationView());
		addView(new ButtonStyleConfigurationView());
		if (ExtensionManager.getPlugin(TicketImportPlugin.class) != null) {
			addView(new TicketImportConfigurationView());
		}

		ConfigurationDialog pluginHost = new ConfigurationDialog(this);
		for (FloreantPlugin plugin : ExtensionManager.getPlugins()) {
			plugin.initConfigurationView(pluginHost);
		}

		btnSave.addActionListener(e -> save());
		btnRevert.addActionListener(e -> revert());
		stateChanged(null);
	}

	public void addView(ConfigurationView view) {
		// Each tab scrolls, so a tall tab still fits a small (e.g. 1024x768) screen.
		JScrollPane scroll = new JScrollPane(view);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		scroll.getHorizontalScrollBar().setUnitIncrement(16);
		views.add(view); // before addTab: adding the first tab selects it and loads its data via stateChanged
		tabbedPane.addTab(view.getName(), scroll);
	}

	/** Loads a tab the first time it is shown, and remembers its values. */
	@Override
	public void stateChanged(ChangeEvent e) {
		int index = tabbedPane.getSelectedIndex();
		if (index < 0 || index >= views.size()) {
			return;
		}
		final ConfigurationView view = views.get(index);
		if (!view.isInitialized()) {
			try {
				view.initialize();
				// after anything the tab queued while loading
				SwingUtilities.invokeLater(() -> savedValues.put(view, values(view)));
			} catch (Exception e1) {
				POSMessageDialog.showError(this, POSConstants.ERROR_MESSAGE, e1);
			}
		}
	}

	/** @return true when every opened tab saved. */
	private boolean save() {
		try {
			for (ConfigurationView view : views) {
				if (view.isInitialized() && !view.save()) {
					return false; // the tab told the user what to fix
				}
			}
			for (ConfigurationView view : views) {
				if (view.isInitialized()) {
					savedValues.put(view, values(view));
				}
			}
			lblStatus.setText("✓ Saved at " + new SimpleDateFormat("h:mm a").format(new Date())); //$NON-NLS-1$ //$NON-NLS-2$
			lblStatus.setForeground(new Color(0x1E, 0x8E, 0x3E));
			TerminalConfigurationView.restartPOS(); // "restart for the configuration to take effect", as before
			return true;
		} catch (PosException x) {
			POSMessageDialog.showError(this, x.getMessage());
		} catch (Exception x) {
			POSMessageDialog.showError(this, POSConstants.ERROR_MESSAGE, x);
		}
		return false;
	}

	/** True when a loaded tab shows values other than the loaded or saved ones. */
	public boolean hasUnsavedChanges() {
		for (ConfigurationView view : views) {
			List<Object> saved = savedValues.get(view);
			if (view.isInitialized() && saved != null && !saved.equals(values(view))) {
				return true;
			}
		}
		return false;
	}

	/** The values a user can change in a tab: text, check boxes and radio buttons, lists, spinners, sliders. */
	private static List<Object> values(Container container) {
		List<Object> values = new ArrayList<Object>();
		collect(container, values);
		return values;
	}

	private static void collect(Component c, List<Object> values) {
		if (c instanceof JTextComponent) {
			values.add(((JTextComponent) c).getText());
			return;
		}
		if (c instanceof JComboBox) {
			JComboBox<?> combo = (JComboBox<?>) c;
			values.add(combo.isEditable() && combo.getEditor() != null ? String.valueOf(combo.getEditor().getItem())
					: String.valueOf(combo.getSelectedItem()));
			return;
		}
		if (c instanceof JSpinner) {
			values.add(String.valueOf(((JSpinner) c).getValue()));
			return;
		}
		if (c instanceof JSlider) {
			values.add(((JSlider) c).getValue());
			return;
		}
		if (c instanceof JList) {
			values.add(Arrays.toString(((JList<?>) c).getSelectedIndices()));
			return;
		}
		if (c instanceof JToggleButton) { // check boxes, radio buttons, toggles (not plain buttons)
			values.add(((JToggleButton) c).isSelected());
		}
		if (c instanceof Container) {
			for (Component child : ((Container) c).getComponents()) {
				collect(child, values);
			}
		}
	}

	/**
	 * Before the page is left or closed: asks Save / Don't Save / Cancel when there are unsaved changes. Don't Save
	 * closes the page, so it opens with the saved values next time.
	 */
	@Override
	public boolean confirmLeave() {
		if (closed || asking || !hasUnsavedChanges()) {
			return true;
		}
		asking = true;
		try {
			Object[] options = { "Save", "Don't Save", "Cancel" }; //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			int choice = JOptionPane.showOptionDialog(SwingUtilities.getWindowAncestor(this),
					"Configuration has changes that are not saved.\nDo you want to save them?", TITLE, //$NON-NLS-1$
					JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[0]);
			if (choice == 0) {
				return save();
			}
			if (choice == 1) {
				discard();
				return true;
			}
			return false; // Cancel, or the question was closed: stay
		} finally {
			asking = false;
		}
	}

	/** Drops the changes: the page is removed, the next open loads the saved values. */
	private void discard() {
		closed = true;
		final JTabbedPane tabs = backOfficeTabs;
		SwingUtilities.invokeLater(() -> {
			if (tabs != null && tabs.indexOfComponent(this) >= 0) {
				tabs.remove(this);
			}
		});
	}

	@Override
	public void addNotify() {
		super.addNotify();
		Container parent = getParent();
		if (parent instanceof JTabbedPane && backOfficeTabs == null) {
			backOfficeTabs = (JTabbedPane) parent;
			backOfficeTabs.addChangeListener(backOfficeTabListener);
			wasShown = backOfficeTabs.getSelectedComponent() == this;
		}
	}

	@Override
	public void removeNotify() {
		closed = true;
		if (backOfficeTabs != null) {
			backOfficeTabs.removeChangeListener(backOfficeTabListener);
			backOfficeTabs = null;
		}
		super.removeNotify();
	}

	/** Multi-tab mode: another Back Office tab was selected while this page had unsaved changes. */
	private void backOfficeTabChanged() {
		if (backOfficeTabs == null || closed || asking) {
			return;
		}
		boolean shown = backOfficeTabs.getSelectedComponent() == this;
		if (shown || !wasShown) {
			wasShown = shown;
			return;
		}
		wasShown = false;
		if (!confirmLeave()) {
			final JTabbedPane tabs = backOfficeTabs;
			SwingUtilities.invokeLater(() -> {
				if (tabs.indexOfComponent(this) >= 0) {
					tabs.setSelectedComponent(this);
					BackOfficeWindow window = POSUtil.getBackOfficeWindow();
					if (window != null) {
						window.setContentTitle(TITLE);
					}
				}
			});
		}
	}

	/** Reopens the page with the saved values, on the same tab. */
	private void revert() {
		BackOfficeWindow window = POSUtil.getBackOfficeWindow();
		if (window == null) {
			return;
		}
		int selected = tabbedPane.getSelectedIndex();
		closed = true; // replaced below: nothing to ask
		JTabbedPane content = window.getTabbedPane();
		int index = content.indexOfComponent(this);
		ConfigurationPage fresh = new ConfigurationPage();
		if (selected >= 0 && selected < fresh.tabbedPane.getTabCount()) {
			fresh.tabbedPane.setSelectedIndex(selected);
		}
		fresh.lblStatus.setText("Changes undone"); //$NON-NLS-1$
		if (index == -1) {
			content.addTab(TITLE, fresh);
		}
		else {
			content.setComponentAt(index, fresh);
		}
		content.setSelectedComponent(fresh);
	}

	/** Opens the page in the Back Office content area, or brings it to the front. */
	public static void open() {
		BackOfficeWindow window = POSUtil.getBackOfficeWindow();
		if (window == null) {
			return;
		}
		JTabbedPane content = window.getTabbedPane();
		int index = content.indexOfTab(TITLE);
		if (index == -1) {
			try {
				content.addTab(TITLE, new ConfigurationPage());
			} catch (Exception e) {
				POSMessageDialog.showError(window, "Could not open " + TITLE + ": " + e.getMessage(), e); //$NON-NLS-1$ //$NON-NLS-2$
				return;
			}
			index = content.indexOfTab(TITLE);
		}
		content.setSelectedIndex(index);
	}
}
