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
package com.floreantpos.swing;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JToolBar;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicButtonUI;

public class POSButtonUI extends BasicButtonUI {
	private static final POSButtonUI INSTANCE = new POSButtonUI();

	public static ComponentUI createUI(JComponent b) {
		return INSTANCE;
	}

	@Override
	public void update(Graphics g, JComponent c) {
		if (c.isOpaque()) {
			AbstractButton b = (AbstractButton) c;
			if (b.getParent() instanceof JToolBar) {
				c.setOpaque(false);
			} else if (b.isContentAreaFilled()) {
				Color color1 = c.getBackground();
				Color color2 = color1.brighter();
				int x = 0;
				int y = 0;
				int width  = c.getWidth();
				int height = c.getHeight();
				GradientPaint gp = new GradientPaint(x, y, color2, width - 2, height - 2, color1, true);
				Graphics2D g2 = (Graphics2D) g;
				g2.setPaint(gp);
				g2.fillRect(x, y, width, height);
			}
		}
		paint(g, c);
	}

	/** Visible push feedback: the face darkens and gets an inner shadow while the button is held down. */
	@Override
	protected void paintButtonPressed(Graphics g, AbstractButton b) {
		if (!b.isContentAreaFilled()) {
			return;
		}
		int w = b.getWidth();
		int h = b.getHeight();
		g.setColor(new Color(0, 0, 0, 45));
		g.fillRect(0, 0, w, h);
		g.setColor(new Color(0, 0, 0, 70));
		g.drawRect(1, 1, w - 3, h - 3);
		g.drawLine(2, 2, w - 3, 2);
	}
}
