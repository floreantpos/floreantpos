package com.floreantpos.ui.views.order;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import net.miginfocom.swing.MigLayout;

import org.apache.commons.lang.StringUtils;

import com.floreantpos.PosLog;
import com.floreantpos.main.Application;
import com.floreantpos.model.MenuGroup;
import com.floreantpos.model.MenuItem;
import com.floreantpos.model.OrderType;
import com.floreantpos.model.Ticket;
import com.floreantpos.model.dao.MenuItemDAO;
import com.floreantpos.swing.POSToggleButton;
import com.floreantpos.swing.PosButton;
import com.floreantpos.swing.PosUIManager;
import com.floreantpos.ui.views.order.actions.ItemSelectionListener;

/**
 * "Search" mode for the order screen. Replaces the category/group/item menu with a
 * search box, an A-Z quick filter, a grid of matching menu item buttons and a large
 * on-screen keyboard. Toggled from the orange Search/Menu button on the ticket panel.
 */
public class MenuSearchView extends JPanel {

	public static final Color ORANGE = new Color(0xF57C00);

	private static final String ALL = "ALL"; //$NON-NLS-1$
	private static final String DIGITS = "#"; //$NON-NLS-1$

	private final JTextField tfSearch = new JTextField();
	private final JLabel lblCount = new JLabel();
	private final MenuItemView resultView = new MenuItemView();
	private final SearchKeyboard keyPad = new SearchKeyboard();
	private JScrollPane letterScroll;
	private JPanel letterRow;
	private PosButton btnLettersLeft;
	private PosButton btnLettersRight;
	private final List<POSToggleButton> letterButtons = new ArrayList<POSToggleButton>();
	private final Timer searchTimer;

	/** All orderable items for the current ticket's order type, loaded when search mode opens. */
	private List<MenuItem> allItems = new ArrayList<MenuItem>();
	private String letterFilter = ALL;

	public MenuSearchView() {
		setLayout(new BorderLayout(0, px(6)));
		setBorder(new EmptyBorder(px(4), px(4), px(4), px(4)));

		searchTimer = new Timer(200, new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				applyFilter();
			}
		});
		searchTimer.setRepeats(false);

		add(createTopPanel(), BorderLayout.NORTH);

		resultView.setBorder(new EmptyBorder(px(4), 0, px(4), 0));
		resultView.addItemSelectionListener(new ItemSelectionListener() {
			@Override
			public void itemSelected(MenuItem menuItem) {
				OrderView.getInstance().getOrderController().itemSelected(menuItem);
			}

			@Override
			public void itemSelectionFinished(MenuGroup parent) {
			}
		});
		add(resultView, BorderLayout.CENTER);

		// Keyboard takes ~26% of screen height (min 170px). On short screens (< 900px) it starts
		// collapsed so the results stay visible; the keyboard button in the search row toggles it.
		int screenH = PosUIManager.getPosScreenHeight();
		keyPad.setPreferredSize(new Dimension(10, Math.max(150, (int) (screenH * 0.22))));
		add(keyPad, BorderLayout.SOUTH);
		setKeyboardVisible(false); // always start with the A-Z bar; the keyboard button shows the keyboard
	}

	/** Keyboard and A-Z bar are alternatives: only one of them is shown at a time. */
	private void setKeyboardVisible(boolean show) {
		keyPad.setVisible(show);
		letterRow.setVisible(!show);
		if (show && !ALL.equals(letterFilter)) {
			setLetterFilter(ALL); // a hidden letter filter would silently narrow results
		}
		revalidate();
		repaint();
		tfSearch.requestFocusInWindow();
	}

	private static final int SMALL_SCREEN_HEIGHT = 900;

	private JPanel createTopPanel() {
		JPanel top = new JPanel(new MigLayout("fillx, hidemode 3, ins 0, gap " + px(6), "[grow,fill][][]", "[]" + px(6) + "[]")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$

		tfSearch.setFont(tfSearch.getFont().deriveFont(Font.PLAIN, (float) px(20)));
		tfSearch.getDocument().addDocumentListener(new DocumentListener() {
			public void insertUpdate(DocumentEvent e) { searchTimer.restart(); }
			public void removeUpdate(DocumentEvent e) { searchTimer.restart(); }
			public void changedUpdate(DocumentEvent e) { searchTimer.restart(); }
		});
		tfSearch.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				// Enter adds the item when exactly one matches
				searchTimer.stop();
				List<MenuItem> result = applyFilter();
				if (result.size() == 1) {
					OrderView.getInstance().getOrderController().itemSelected(result.get(0));
				}
			}
		});

		JLabel lblIcon = new JLabel(createSearchIcon(px(26), ORANGE));

		PosButton btnClear = new PosButton("CLEAR"); //$NON-NLS-1$
		btnClear.setFocusable(false);
		btnClear.setFont(btnClear.getFont().deriveFont(Font.BOLD, (float) px(14)));
		btnClear.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				clearSearch();
			}
		});

		lblCount.setFont(lblCount.getFont().deriveFont(Font.PLAIN, (float) px(14)));

		PosButton btnKeyboard = new PosButton(com.floreantpos.IconFactory.getIcon("/images/", "keyboard.png")); //$NON-NLS-1$ //$NON-NLS-2$
		btnKeyboard.setFocusable(false);
		btnKeyboard.setToolTipText("Show / hide keyboard"); //$NON-NLS-1$
		btnKeyboard.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				setKeyboardVisible(!keyPad.isVisible());
			}
		});

		int rowH = px(44);
		JPanel searchRow = new JPanel(new MigLayout("fillx, ins 0, gap " + px(6), "[][grow,fill][][][]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$
		searchRow.add(lblIcon);
		searchRow.add(tfSearch, "wmin 80, h " + rowH + "!"); //$NON-NLS-1$ //$NON-NLS-2$
		searchRow.add(btnKeyboard, "w " + px(64) + "!, h " + rowH + "!"); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		searchRow.add(btnClear, "w " + px(90) + "!, h " + rowH + "!"); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		searchRow.add(lblCount, "w " + px(70) + "!"); //$NON-NLS-1$ //$NON-NLS-2$
		top.add(searchRow, "span, growx, wrap"); //$NON-NLS-1$

		LetterBar letters = new LetterBar(px(38), px(3));
		addLetterButton(letters, ALL);
		for (char c = 'A'; c <= 'Z'; c++) {
			addLetterButton(letters, String.valueOf(c));
		}
		addLetterButton(letters, DIGITS);

		// When the letters do not fit (small screens), < and > buttons at the ends scroll them by a page.
		letterScroll = new JScrollPane(letters, JScrollPane.VERTICAL_SCROLLBAR_NEVER, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		letterScroll.setBorder(null);
		btnLettersLeft = createLetterArrow(false);
		btnLettersRight = createLetterArrow(true);
		letterRow = new JPanel(new MigLayout("ins 0, gap " + px(3) + ", hidemode 3, fillx", "[][grow,fill][]", "")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$
		letterRow.add(btnLettersLeft, "w " + px(40) + "!, h " + px(44) + "!"); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		letterRow.add(letterScroll, "wmin 0, h " + px(44) + "!"); //$NON-NLS-1$ //$NON-NLS-2$
		letterRow.add(btnLettersRight, "w " + px(40) + "!, h " + px(44) + "!"); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		letterScroll.getViewport().addChangeListener(new javax.swing.event.ChangeListener() {
			@Override
			public void stateChanged(javax.swing.event.ChangeEvent e) {
				updateLetterArrows();
			}
		});
		top.add(letterRow, "span, growx, wmin 0"); //$NON-NLS-1$
		return top;
	}

	private PosButton createLetterArrow(final boolean right) {
		PosButton b = new PosButton(right ? "›" : "‹"); //$NON-NLS-1$ //$NON-NLS-2$
		b.setFocusable(false);
		b.setFont(b.getFont().deriveFont(Font.BOLD, (float) px(24)));
		b.setForeground(ORANGE);
		b.setToolTipText(right ? "More letters" : "Previous letters"); //$NON-NLS-1$ //$NON-NLS-2$
		b.setVisible(false);
		b.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				scrollLetters(right);
			}
		});
		return b;
	}

	/** Scrolls the A-Z bar by most of its visible width. */
	private void scrollLetters(boolean right) {
		javax.swing.JViewport vp = letterScroll.getViewport();
		int viewW = vp.getExtentSize().width;
		int maxX = Math.max(0, vp.getViewSize().width - viewW);
		int step = Math.max(px(40), viewW * 3 / 4);
		int x = vp.getViewPosition().x + (right ? step : -step);
		vp.setViewPosition(new java.awt.Point(Math.max(0, Math.min(maxX, x)), 0));
	}

	/** Shows the arrows only when the letters overflow; each is enabled while there is more in its direction. */
	private void updateLetterArrows() {
		if (btnLettersLeft == null) {
			return;
		}
		javax.swing.JViewport vp = letterScroll.getViewport();
		int viewW = vp.getExtentSize().width;
		int fullW = vp.getViewSize().width;
		boolean overflow = fullW > viewW + 1; // the bar stretches to the viewport when the letters fit, so no flicker
		int x = vp.getViewPosition().x;
		if (btnLettersLeft.isVisible() != overflow) {
			btnLettersLeft.setVisible(overflow);
			btnLettersRight.setVisible(overflow);
			letterRow.revalidate();
		}
		btnLettersLeft.setEnabled(x > 0);
		btnLettersRight.setEnabled(x + viewW < fullW - 1);
	}

	/**
	 * Compact 3-row keyboard that types into the search box. The 123/ABC key switches the
	 * rows between letters and numbers/symbols, so no permanent number row is needed.
	 */
	private class SearchKeyboard extends JPanel {
		private final String[][] alphaRows = {
				{ "Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P" }, //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$ //$NON-NLS-5$ //$NON-NLS-6$ //$NON-NLS-7$ //$NON-NLS-8$ //$NON-NLS-9$ //$NON-NLS-10$
				{ "A", "S", "D", "F", "G", "H", "J", "K", "L", "'" }, //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$ //$NON-NLS-5$ //$NON-NLS-6$ //$NON-NLS-7$ //$NON-NLS-8$ //$NON-NLS-9$ //$NON-NLS-10$
				{ "Z", "X", "C", "V", "B", "N", "M", "-", ",", "." } }; //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$ //$NON-NLS-5$ //$NON-NLS-6$ //$NON-NLS-7$ //$NON-NLS-8$ //$NON-NLS-9$ //$NON-NLS-10$
		private final String[][] numericRows = {
				{ "1", "2", "3", "4", "5", "6", "7", "8", "9", "0" }, //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$ //$NON-NLS-5$ //$NON-NLS-6$ //$NON-NLS-7$ //$NON-NLS-8$ //$NON-NLS-9$ //$NON-NLS-10$
				{ "-", "/", "&", "'", "(", ")", "#", "%", "+", "*" }, //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$ //$NON-NLS-5$ //$NON-NLS-6$ //$NON-NLS-7$ //$NON-NLS-8$ //$NON-NLS-9$ //$NON-NLS-10$
				{ "@", ":", ";", "!", "?", "=", "_", "$", ",", "." } }; //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$ //$NON-NLS-5$ //$NON-NLS-6$ //$NON-NLS-7$ //$NON-NLS-8$ //$NON-NLS-9$ //$NON-NLS-10$

		private final PosButton[][] keys = new PosButton[3][10];
		private final PosButton btnMode = new PosButton();
		private boolean numeric;

		SearchKeyboard() {
			super(new BorderLayout(px(4), 0));
			Font keyFont = getFont().deriveFont(Font.BOLD, (float) px(20));

			JPanel grid = new JPanel(new GridLayout(3, 10, px(3), px(3)));
			ActionListener typeKey = new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					tfSearch.setText(tfSearch.getText() + ((PosButton) e.getSource()).getText().toLowerCase(Locale.ROOT));
					tfSearch.requestFocusInWindow();
				}
			};
			for (int r = 0; r < 3; r++) {
				for (int c = 0; c < 10; c++) {
					PosButton key = new PosButton();
					key.setFocusable(false);
					key.setFont(keyFont);
					key.setMargin(new java.awt.Insets(0, 0, 0, 0));
					key.addActionListener(typeKey);
					keys[r][c] = key;
					grid.add(key);
				}
			}
			add(grid, BorderLayout.CENTER);

			Font sideFont = getFont().deriveFont(Font.BOLD, (float) px(15));
			btnMode.setFocusable(false);
			btnMode.setFont(sideFont);
			btnMode.setUI(new javax.swing.plaf.basic.BasicButtonUI());
			btnMode.setOpaque(true);
			btnMode.setBorderPainted(false);
			btnMode.setBackground(ORANGE);
			btnMode.setForeground(Color.WHITE);
			btnMode.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					numeric = !numeric;
					updateKeyLabels();
					tfSearch.requestFocusInWindow();
				}
			});

			PosButton btnSpace = new PosButton("SPACE"); //$NON-NLS-1$
			btnSpace.setFocusable(false);
			btnSpace.setFont(sideFont);
			btnSpace.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					tfSearch.setText(tfSearch.getText() + " "); //$NON-NLS-1$
					tfSearch.requestFocusInWindow();
				}
			});

			PosButton btnBack = new PosButton("← DEL"); //$NON-NLS-1$
			btnBack.setFocusable(false);
			btnBack.setFont(sideFont);
			btnBack.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					String text = tfSearch.getText();
					if (text.length() > 0) {
						tfSearch.setText(text.substring(0, text.length() - 1));
					}
					tfSearch.requestFocusInWindow();
				}
			});

			JPanel side = new JPanel(new GridLayout(3, 1, 0, px(3)));
			side.add(btnMode);
			side.add(btnSpace);
			side.add(btnBack);
			side.setPreferredSize(new Dimension(px(110), 10));
			add(side, BorderLayout.EAST);

			updateKeyLabels();
		}

		private void updateKeyLabels() {
			String[][] rows = numeric ? numericRows : alphaRows;
			for (int r = 0; r < 3; r++) {
				for (int c = 0; c < 10; c++) {
					keys[r][c].setText(rows[r][c]);
				}
			}
			btnMode.setText(numeric ? "ABC" : "123"); //$NON-NLS-1$ //$NON-NLS-2$
		}
	}

	/**
	 * One row of equal-width letter buttons. Fills the viewport width when there is room;
	 * otherwise keeps each button at its minimum width and lets the scroll pane scroll.
	 */
	private class LetterBar extends JPanel implements Scrollable {
		private final int minButtonWidth;

		LetterBar(int minButtonWidth, int gap) {
			super(new GridLayout(1, 0, gap, 0));
			this.minButtonWidth = minButtonWidth;
		}

		private int minTotalWidth() {
			GridLayout g = (GridLayout) getLayout();
			int n = getComponentCount();
			return n * minButtonWidth + Math.max(0, n - 1) * g.getHgap();
		}

		@Override
		public Dimension getPreferredSize() {
			return new Dimension(minTotalWidth(), px(44));
		}

		public Dimension getPreferredScrollableViewportSize() {
			return getPreferredSize();
		}

		public int getScrollableUnitIncrement(java.awt.Rectangle r, int orientation, int direction) {
			return minButtonWidth;
		}

		public int getScrollableBlockIncrement(java.awt.Rectangle r, int orientation, int direction) {
			return r.width - minButtonWidth;
		}

		public boolean getScrollableTracksViewportWidth() {
			return getParent() instanceof JViewport && getParent().getWidth() >= minTotalWidth();
		}

		public boolean getScrollableTracksViewportHeight() {
			return true;
		}
	}

	private void addLetterButton(JPanel panel, final String letter) {
		final POSToggleButton button = new POSToggleButton(letter);
		button.setFocusable(false);
		button.setFont(button.getFont().deriveFont(Font.BOLD, (float) px(15)));
		button.setMargin(new java.awt.Insets(0, 0, 0, 0));
		button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				setLetterFilter(letter);
			}
		});
		letterButtons.add(button);
		panel.add(button);
	}

	private void setLetterFilter(String letter) {
		letterFilter = letter;
		for (POSToggleButton b : letterButtons) {
			b.setSelected(b.getText().equals(letter));
		}
		applyFilter();
		tfSearch.requestFocusInWindow();
	}

	private void clearSearch() {
		tfSearch.setText(""); //$NON-NLS-1$
		setLetterFilter(ALL);
	}

	/** Called whenever search mode is shown: reloads items for the current ticket's order type. */
	public void activate() {
		loadItems();
		clearSearch();
		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				tfSearch.requestFocusInWindow();
			}
		});
	}

	private void loadItems() {
		allItems = new ArrayList<MenuItem>();
		try {
			Ticket ticket = OrderView.getInstance().getCurrentTicket();
			OrderType orderType = ticket != null ? ticket.getOrderType() : null;
			List<MenuItem> items = new MenuItemDAO().findByParent(Application.getInstance().getTerminal(), null, orderType, false);
			if (items != null) {
				// The order-type join can return duplicates; keep one per id
				Map<Integer, MenuItem> unique = new LinkedHashMap<Integer, MenuItem>();
				for (MenuItem item : items) {
					if (item != null && item.getId() != null) {
						unique.put(item.getId(), item);
					}
				}
				allItems.addAll(unique.values());
			}
			Collections.sort(allItems, new Comparator<MenuItem>() {
				@Override
				public int compare(MenuItem a, MenuItem b) {
					return StringUtils.defaultString(a.getName()).compareToIgnoreCase(StringUtils.defaultString(b.getName()));
				}
			});
		} catch (Exception e) {
			PosLog.error(getClass(), e);
		}
	}

	private List<MenuItem> applyFilter() {
		String query = StringUtils.trimToEmpty(tfSearch.getText()).toLowerCase(Locale.ROOT);
		List<MenuItem> result = new ArrayList<MenuItem>();
		for (MenuItem item : allItems) {
			String name = StringUtils.defaultString(item.getName());
			String lowerName = name.toLowerCase(Locale.ROOT);

			if (!ALL.equals(letterFilter)) {
				char first = name.isEmpty() ? ' ' : Character.toUpperCase(name.charAt(0));
				if (DIGITS.equals(letterFilter) ? Character.isLetter(first) : first != letterFilter.charAt(0)) {
					continue;
				}
			}
			if (query.length() > 0 && !lowerName.contains(query) && !query.equals(String.valueOf(item.getId()))
					&& !query.equalsIgnoreCase(StringUtils.defaultString(item.getBarcode()))) {
				continue;
			}
			result.add(item);
		}
		resultView.setSearchResults(result);
		lblCount.setText(result.size() + (result.size() == 1 ? " item" : " items")); //$NON-NLS-1$ //$NON-NLS-2$
		return result;
	}

	private static int px(int size) {
		double byScreen = Math.max(1.0, PosUIManager.getPosScreenHeight() / 1000.0);
		return (int) Math.round(size * Math.max(PosUIManager.getScreenScaleFactor(), byScreen));
	}

	/** Flat magnifying-glass icon. */
	public static ImageIcon createSearchIcon(int size, Color color) {
		BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = img.createGraphics();
		try {
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(color);
			float stroke = Math.max(2f, size / 9f);
			g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			int d = Math.round(size * 0.58f);
			int o = Math.round(stroke);
			g2.drawOval(o, o, d, d);
			int hs = o + Math.round(d * 0.85f);
			g2.drawLine(hs, hs, size - o, size - o);
		} finally {
			g2.dispose();
		}
		return new ImageIcon(img);
	}

	/** Flat 2x2 tile icon used for the "Menu" state of the toggle button. */
	public static ImageIcon createMenuIcon(int size, Color color) {
		BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = img.createGraphics();
		try {
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(color);
			int pad = Math.max(1, size / 10);
			int gap = Math.max(2, size / 8);
			int cell = (size - 2 * pad - gap) / 2;
			int arc = Math.max(2, cell / 4);
			for (int r = 0; r < 2; r++) {
				for (int c = 0; c < 2; c++) {
					g2.fillRoundRect(pad + c * (cell + gap), pad + r * (cell + gap), cell, cell, arc, arc);
				}
			}
		} finally {
			g2.dispose();
		}
		return new ImageIcon(img);
	}
}
