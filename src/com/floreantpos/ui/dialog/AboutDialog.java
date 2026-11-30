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
package com.floreantpos.ui.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.floreantpos.IconFactory;
import com.floreantpos.Messages;
import com.floreantpos.main.Application;
import com.floreantpos.swing.CopyButton;
import com.floreantpos.util.POSUtil;
import com.orocube.common.util.TerminalUtil;

import net.miginfocom.swing.MigLayout;

/** About Floreant POS: full logo, version, who maintains it, the licence, and this terminal's code. */
public class AboutDialog extends POSDialog {
	private static final String WEBSITE = "https://orocube.com"; //$NON-NLS-1$
	private static final Color TEXT = new Color(0x1F, 0x29, 0x33);
	private static final Color MUTED = new Color(0x5F, 0x6B, 0x7A);
	private static final Color LINE = new Color(0xDD, 0xE1, 0xE6);
	private static final Color SOFT = new Color(0xF4, 0xF5, 0xF7);
	private static final Color LINK = new Color(0x14, 0x5D, 0xA0);
	private static final Color GREEN = new Color(0x2E, 0x7D, 0x32);

	public AboutDialog() {
		super(POSUtil.getBackOfficeWindow(), Messages.getString("AboutDialog.0")); //$NON-NLS-1$
		if (Application.getApplicationIcon() != null) {
			setIconImage(Application.getApplicationIcon().getImage());
		}
		setResizable(false);
	}

	@Override
	protected void initUI() {
		getContentPane().removeAll(); // the dialog base class may call this twice
		getContentPane().setLayout(new BorderLayout());

		JPanel page = new JPanel(new MigLayout("wrap 1, insets 28 36 20 36, gapy 0", "[center, 520!]")); //$NON-NLS-1$ //$NON-NLS-2$
		page.setBackground(Color.WHITE);

		JLabel logo = new JLabel(IconFactory.getIcon("/ui_icons/", "header-logo-orig.png")); //$NON-NLS-1$ //$NON-NLS-2$
		page.add(logo, "gapbottom 10"); //$NON-NLS-1$

		JLabel version = new JLabel("Version " + Application.VERSION); //$NON-NLS-1$
		version.setForeground(MUTED);
		version.setFont(version.getFont().deriveFont(Font.PLAIN, 13f));
		page.add(version, "gapbottom 16"); //$NON-NLS-1$

		JLabel free = new JLabel("LIFETIME FREE  \u00B7  OPEN SOURCE"); //$NON-NLS-1$
		free.setOpaque(true);
		free.setBackground(new Color(0xE6, 0xF4, 0xE7));
		free.setForeground(GREEN);
		free.setFont(free.getFont().deriveFont(Font.BOLD, 12f));
		free.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
		page.add(free, "gapbottom 16"); //$NON-NLS-1$

		JLabel about = new JLabel("<html><div style='text-align:center; width:360px'>" //$NON-NLS-1$
				+ "Floreant POS is lifetime free, open source restaurant point of sale software. " //$NON-NLS-1$
				+ "Since 2008 it has been maintained by <b>OROCUBE LLC</b>.</div></html>"); //$NON-NLS-1$
		about.setForeground(TEXT);
		about.setFont(about.getFont().deriveFont(Font.PLAIN, 14f));
		about.setHorizontalAlignment(SwingConstants.CENTER);
		page.add(about, "gapbottom 10"); //$NON-NLS-1$

		JLabel link = new JLabel("<html>Visit <u>" + WEBSITE + "</u></html>"); //$NON-NLS-1$
		link.setForeground(LINK);
		link.setFont(link.getFont().deriveFont(Font.BOLD, 14f));
		link.setToolTipText(WEBSITE);
		link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		link.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				Application.getInstance().openWebpage(WEBSITE);
			}
		});
		page.add(link, "gapbottom 22"); //$NON-NLS-1$

		// this terminal's code, for support and licences
		JPanel terminal = new JPanel(new MigLayout("insets 10 14 10 8, gap 8", "[][grow][]")); //$NON-NLS-1$ //$NON-NLS-2$
		terminal.setBackground(SOFT);
		terminal.setBorder(BorderFactory.createLineBorder(LINE));
		JLabel lblTerminal = new JLabel("TERMINAL"); //$NON-NLS-1$
		lblTerminal.setForeground(MUTED);
		lblTerminal.setFont(lblTerminal.getFont().deriveFont(Font.BOLD, 11f));
		final String code = terminalCode();
		JLabel lblCode = new JLabel(code);
		lblCode.setForeground(TEXT);
		lblCode.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
		terminal.add(lblTerminal);
		terminal.add(lblCode);
		terminal.add(new CopyButton(() -> code, 16));
		page.add(terminal, "growx, gapbottom 14"); //$NON-NLS-1$

		JLabel licence = new JLabel("<html><div style='text-align:center'>Licensed under the MRPL 1.2 (Mozilla Public License 1.1 with attribution).<br>" //$NON-NLS-1$
				+ "\u00A9 2008-2026 OROCUBE LLC</div></html>"); //$NON-NLS-1$
		licence.setForeground(MUTED);
		licence.setFont(licence.getFont().deriveFont(Font.PLAIN, 11f));
		page.add(licence);

		JPanel bar = new JPanel(new MigLayout("insets 10 16 10 16", "[grow][]")); //$NON-NLS-1$ //$NON-NLS-2$
		bar.setBackground(Color.WHITE);
		bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, LINE));
		JButton btnOk = new JButton(Messages.getString("AboutDialog.5")); //$NON-NLS-1$
		btnOk.addActionListener(e -> dispose());
		bar.add(btnOk, "skip 1, w 90!"); //$NON-NLS-1$
		getRootPane().setDefaultButton(btnOk);

		getContentPane().add(page, BorderLayout.CENTER);
		getContentPane().add(bar, BorderLayout.SOUTH);
	}

	/** This computer's terminal code (the same as on the bottom bar of the POS). */
	public static String terminalCode() {
		try {
			return TerminalUtil.getSystemUID();
		} catch (Throwable e) {
			return ""; //$NON-NLS-1$
		}
	}
}
