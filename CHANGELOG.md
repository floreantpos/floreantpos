# Floreant POS 2.2.2 Beta — Release Notes

**Release:** 2.2.2 Beta (build 2220)
**Based on:** 2.2.1 Beta (build 2210)
**Date:** 2026-12-02

## Changed
- **Configuration opens as a Back Office page** (Administration → Configuration) instead of a pop-up window.
  Same tabs as before (Restaurant, Terminal, Card, Database, Tax, Button Style, plus plugin tabs), each loaded when
  first opened.
  - **Save** saves every opened tab and shows the usual restart notice; the page stays open.
  - **Revert** reloads the saved values.
  - Other Back Office pages can be used while it is open.

## Added
- **Unsaved changes prompt.** Leaving Configuration with changes that are not saved (another sidebar item, another
  open page, the page's close button, or closing Back Office) asks **Save / Don't Save / Cancel**. Cancel stays on
  the page; Don't Save drops the changes.

## Plugins
- No change for plugins: tabs added through `initConfigurationView(JDialog)` (`ConfigurationDialog.addView`) appear
  on the page.

---

# Floreant POS 2.2.1 Beta — Release Notes

**Release:** 2.2.1 Beta (build 2210)
**Based on:** 2.2 Beta (build 2200)
**Date:** 2026-12-02

A fix release: removing items from orders that were already sent to the kitchen or printed is now controlled and recorded.

## Fixed
- **"Allow to delete printed ticket item" did not stop deleting.** With the setting off, an item could still be deleted
  right after Send (the Delete button kept its earlier state), items sold by weight or fraction could always be deleted,
  and the Delete action itself never checked the setting. The check now happens when Delete is pressed.

## Changed
- The setting is renamed **"Allow deleting items after they are sent to the kitchen"**
  (Back Office → Configuration → Terminal → Ordering Behavior). It is per terminal, as before.

## Added
- **Manager approval to delete items from a printed ticket.** Once the customer receipt of a ticket has been printed,
  deleting an item needs approval. Items already sent to the kitchen need approval too when the setting above is off.
  - A user with the **Modify Printed Ticket** permission (Back Office → User Types; Administrator and Manager have it
    by default) deletes directly.
  - Anyone else is asked for the secret key (PIN) of a user who has that permission. Cancel or a key without the
    permission leaves the item on the ticket.
- **Journal entry for every deleted sent or printed item.** Back Office → Journal shows a **DELETE ITEM** row: ticket,
  quantity, item, amount, why it was protected (sent to kitchen / receipt printed), who approved it and the terminal.
- Every customer receipt print is now recorded (Guest Check print list), so the POS knows which tickets were printed.
  Receipts printed before 2.2.1 are not recorded.

---

# Floreant POS 2.2 Beta — Release Notes

**Release:** 2.2 Beta (build 2200)
**Based on:** 2.1 Beta (build 2100)
**Date:** 2026-11-30

This beta brings printers and devices together on one Back Office page, opens the POS to print plugins, and polishes the everyday screens: a screen saver on auto log-off, a private secret-key prompt, payment icons on the Settle screen and a new About box.

---

## Added

### Back Office
- **Printers & Peripherals page.** A new sidebar section lists Printers, Kitchen Routing, Kitchen Display, Cash Drawer, Customer Display and (when available) Scale and Caller ID. Each opens in one page with its own Save and Revert. These settings no longer appear in the Configuration dialog.
- **About box** redesigned: full Floreant POS logo, version, a "Lifetime free · open source" note, a link to https://orocube.com and the licence (MRPL 1.2).
- The About box shows this computer's **terminal code** with a Copy button.

### POS screens
- **Back Office button** in the top bar (was "Others"): opens Back Office directly.
- **Terminal code on the status bar** ("TERMINAL - …") with a Copy button, for support and licences.
- **Settle screen payment icons:** Cash, Multi Currency Cash, Credit Card, Debit Card, Gift, Other and Cancel each have their own coloured icon. They are drawn, so they stay sharp at every screen size.
- **Screen saver on auto log-off.** Instead of the dark screen, the POS screen is blurred and frosted and the Floreant POS logo with a minimal clock drifts across it. A tap, click or key opens the secret-key prompt; Cancel goes to the login screen as before.
- **Private secret-key prompt.** While a secret key is asked (auto log-off, manager approval, tables, bar tabs), the screen behind it is blurred so nothing on it can be read.

### Plugins
- **Print plugin hooks.** A receipt print plugin (`ReceiptPrintPlugin`) can print order, payment and refund receipts, and a kitchen print plugin (`KitchenPrintPlugin`) can print kitchen tickets. When no such plugin is installed, or it is turned off, the POS prints the built-in way.
- Plugins can add their own sections to the Printers & Peripherals page and hide a built-in one they replace.
- Order Info shows the receipt the way an installed receipt print plugin prints it.

---

## Notes
- Version 2.2-beta (build 2200). Build output is `target/floreant-2.2`, with `target/floreantpos-2.2-beta-build2200.zip`; `mvn package -P win32` / `-P win64` build `floreantpos-2.2-beta-build2200-win32.zip` / `-win64.zip`.
- The packages ship with an empty `plugins` folder. Print plugins are installed separately.

---

# Floreant POS 2.1 Beta — Release Notes

**Release:** 2.1 Beta (build 2100)
**Based on:** 2.0 Beta (build 2001)
**Date:** 2026-11-27

This beta focuses on day-to-day order taking: faster item search, a compact modifier dialog, switching between held orders, a reworked Settle screen, guided printer setup, seat handling fixes, multi-monitor fixes, a full pass for small (1024×768) screens, a refreshed login screen and a simulated card test mode.

---

## Added

### Order screen
- **Search / Menu toggle.** The orange button at the top of the ticket switches the menu area between the category/item menu and a full-size item search. Search results appear as item buttons.
  - Search matches item name, item number or barcode. Enter adds the item when there is exactly one match.
  - An A–Z letter bar filters by first letter (scrolls on small screens). It is hidden while the on-screen keyboard is shown.
  - Compact 3-row on-screen keyboard with a 123/ABC toggle.
  - Fits 1024×768: on small screens the keyboard starts hidden.
- **Barcode icon** with a tooltip beside the top item-number/barcode input.
- **Order label** under the search bar: "Order/Ticket #123", or "New Order/Ticket" before the order is saved, with the order type icon, order type and table on the right.
- **Discount button** on the bottom bar. It opens the same discount/coupon picker as the Settle screen for the whole order (needs the Add Discount permission).
- **Customer button** shows the selected customer's name ("Customer: First Last").
- **Cooking Instruction** moved to the ticket's side bar next to Delete.

### Open Orders and Hold
- **Open Orders** button in the header: lists today's open orders, most recently held first, with order type icon, ticket number, order type, table, customer, time held and total. Tap one to switch to it.
- When switching away from an order that has items, a prompt asks: **Hold it and switch**, **Discard it / Discard my changes and switch**, or **Stay on this order**.
- **Hold Order** now shows an "Order #N is parked (on hold)" confirmation with today's held orders to reopen, **+ New Order** (same order type) and **Done**.

### Modifiers
- **Compact "Modifiers / Options" dialog** (Back Office → Terminal → Modifier Window: Compact, on by default). Small dialog with each modifier as a name and an on/off switch, group status tags ("Choose 1", "✓ Choose 1", "Optional · up to N") and a running summary such as "Provolone (+0.50), Omelette, Extra Hot" with the total. Turning the option off restores the full-screen modifier screen.

### Settle (payment) screen
- Payment side takes about 42% of the width (at least 440 px), so it grows on large screens and still fits 1024×768.
- Item grid with clear grid lines, neutral grey colours, 16 pt text and 44 px rows.
- Items **grouped by seat** under merged seat header rows (Shared, Seat 1, Seat 2…); seat marker lines and empty seats are not listed.
- Subtotal, Discount, Tax, Delivery Charge and Tips as fixed rows under the grid, with **Update Discount**, **Update Delivery Charge** and **Update Gratuity** buttons beside their rows.
- Total, Paid, Due (red while money is owed) and the Tendered input together on the payment side.
- Thinner Exact / No Sale / Round and Gratuity / Discount / Print rows.

### Printing
- **Receipt printer setup on Print:** when no receipt printer is configured, Print shows "Receipt printer is not configured" with this computer's printers. Save & Print stores the choice the same way Back Office does and prints.
- **Kitchen printer setup on Send:** when the order has kitchen items and no kitchen printer exists, Send shows the installed printers with tick boxes. The ticked printers are saved as kitchen printers in a new default printer group (KitchenPrinters001, 002, …) and the order prints on all of them.
- Send with nothing for the kitchen (drinks only, or already sent) now says "Nothing new to send to the kitchen" instead of a printer error.

### Header and look
- Header buttons show a small icon and a name (Home, Open Orders, Quick Setup, Others, Drawer, Clock In/Out, Logout, Shutdown), drawn as raised, rounded buttons like the menu item cards. On narrow screens they fall back to icons with tooltips. The Switchboard button is hidden (Open Orders covers switching orders).
- POS buttons show a pressed effect while held down.
- **Restaurant name in a handwritten font** on the login screen and in the Back Office status bar. The font, *fl-store-name*, is a modified version of "Shadows Into Light" by Kimberly Geswein (SIL Open Font License 1.1): renamed, limited to A–Z, a–z, apostrophe and hyphen, and thickened. Its license and attribution are in `src/com/floreantpos/fonts/`; the build script is `tools/fonts/make_fl_store_name.py`. Other characters in a name use the normal UI font.

### Card payments
- **Simulated approvals in test mode:** with Sandbox Mode on and no merchant account saved, card payments (keyed, swiped, pre-auth, capture, void) are approved locally with transaction ID "Dummy Test Tx 001" and auth code TEST00, without contacting Authorize.Net. With a merchant account saved, sandbox payments go to Authorize.Net's sandbox as before; live mode is unchanged.

---

## Fixed

- **New customer named "null null":** creating a customer filled first and last name with "null".
- **Dialogs on the wrong monitor:** with two monitors, full-screen dialogs (customer selection, table selection, settle, modifiers) opened on the main monitor at its size and were cut off on the POS monitor. They now open on the monitor the POS is on, at that monitor's size. The new-customer form also opens over the customer screen.
- **Seat lines had a price:** seat lines showed 0.00 on the order screen, Settle screen, receipts and customer display.
- **Lone seat sent to the kitchen:** a seat line without new items printed a kitchen ticket with only "Seat** 1". A seat line now prints only with its seat's new items, on the printers those items go to.
- **Empty seat lines piled up:** choosing Seat 1 then Seat 2 with nothing in between kept both lines; the empty one is now replaced, and choosing the same seat again does nothing.
- **Send refused with "No kitchen printer is configured"** before checking whether the order had anything for the kitchen.
- **Print did nothing** when no receipt printer was configured (now offers printer setup).
- **Square boxes in the Back Office sidebar:** section headers used arrow characters that Segoe UI lacks; the arrows are now drawn.
- **Login screen kept the old restaurant name** after it was changed in Back Office; it now re-reads the name each time it is shown, and Restaurant Properties refreshes the app's copy after saving.
- **Keyed test cards were always declined** in Sandbox Mode without a merchant account ("The merchant login ID or password is invalid"); they are now approved in simulated mode (see above).
- **Select Customer form** was too small on high-resolution screens.
- **POS froze on small screens:** shortening a long item name to fit a menu button looped forever (narrow buttons at 1024×768). Fixed in both button styles.
- **1024×768 layout** (tested end to end on a real 1024×768 monitor):
  - Header buttons switch to icons only instead of overlapping the logo.
  - Order screen bottom bar: buttons shrink and use short names (Misc, Hold, Send, Cancel) so Send and Cancel stay visible on dine-in orders.
  - Back Office **Configuration** opened larger than the screen with OK / Cancel out of reach; it now fits and its tabs scroll. All standard POS dialogs are kept inside the screen and open centred on the POS window.
  - Startup License dialog: "Skip & Continue" is no longer cut off.
  - Menu item cards: the name and price always fit; small top margin above the grid.
  - Search mode: the keyboard starts hidden on a small POS screen (it measured the primary monitor); the A–Z bar has ‹ › buttons when the letters do not fit.
  - Settle: the payment buttons no longer run off the right edge.
  - Card Payment: the keyed-entry keyboard is no longer cut off.
- **Check marks shown as boxes** in modifier group tags and the "Order parked" banner; they are now drawn.
- **"We are sorry, an error has occurred"** after auto log-off while the payment screen was open.

### Changed
- **Login screen:** raised 3D buttons like the header, the button block sized from the screen, and the restaurant name in the Floreant logo blue.
- **Compact modifier dialog fonts** no longer scale with screen height.

---

## Notes

- Build output is now `target/floreant-2.1`, with `target/floreantpos-2.1-beta-build2100.zip`.
- Windows packages with Java included: `mvn package -P win32` and `mvn package -P win64` build `floreantpos-2.1-beta-build2100-win32.zip` / `-win64.zip`, each with a bundled Java 8 runtime (32-bit / 64-bit, taken from `~/java/win32/jre` and `~/java/win64/jre`) and `floreantpos.exe`. They now contain the same files as the standard package. `floreantpos.bat` always uses the bundled Java; the `.exe` launcher may prefer a Java 8 already installed on the PC.
- Plugins are no longer bundled: the package's `plugins` folder is empty, and plugin jars are kept out of git (`plugins/*.jar` in `.gitignore`). Install plugins by copying their jars into `plugins/`.
- Database schema is unchanged from 2.0 Beta; existing databases work as they are.
- Simulated card approvals are for testing only and never apply with Sandbox Mode off.

---

# Floreant POS 2.0 Beta — Release Notes

**Release:** 2.0 Beta (build 2001)
**Base revision:** r1960  
**Date:** 2026-05-23

This beta release is a major UI and platform refresh covering the order screen, back office, a brand-new Cash & Card Management module, drawer status workflow, dashboard charts, payment flow improvements, and dependency stack upgrades.

---

## Order Screen

### New Look & Feel
- **Card-style menu item buttons** — Square POS-inspired tiles with solid colored background, soft three-layer drop shadow, food image with rounded corners, and a white label band showing item name and price.
- **Square grid layout** — items render as true squares in 5–9 columns with a uniform 10 px gap, resizing fluidly with the window.
- **Removed `TitledBorder`** from all order-screen panels (Category, Group, Menu Item, Ticket). Replaced with 2 px empty padding for a unified look.
- **Consistent action button styling** — Customer, Cook. Inst., Misc Item, Hold Order, Send Kitchen, Cancel Order all share the card-flat style with a left-aligned icon.

### Total Button
- Moved into the bottom action row with width tracking the ticket panel column.
- **Dark orange active state** (#D95B00) with **white text** when cart has items.
- Subtle hover tint that stays orange (no yellow shift).
- Custom flat dollar-sign icon matching the other action button icons.
- Live amount updates on every item add/remove for all order types.
- Action row height reduced to keep UI compact.

### Bug Fixes
- Pay Total button was navigating to Table Selection instead of the Payment screen — fixed.
- Sales report columns showing raw `16.75999…` values — all money columns now formatted to 2 decimal places.

---

## Cash & Card Management

New dialog accessible from the **cash register icon** in the top header bar and from the Other Functions screen. Contains five tabs:

### Dashboard
- **4 KPI cards** — Today's Gross Revenue, Cash in Drawer, Tickets, Charged Tips (aggregated across all today's drawer sessions).
- **Daily Trend chart** — Accountable vs Actual line chart for the current month, one data point per closed drawer session per day.
- **Hourly Sales chart** — bar chart of today's ticket revenue by hour of day (12 AM–11 PM).
- **Card vs Cash pie chart** — donut chart of today's cash vs card payment split.
- **Sales Summary visual** — stacked bars showing Net Sales / Tax / Tips proportions with cash drawer position.
- **Latest Items Sold** — colored bar per item, sourced from today's ticket items ordered by time descending.
- All charts use Arial font with explicit white background (no theme-font or dark-theme inheritance).

### Shifts & Cash Registers  *(Manager permission required)*
- Grid showing every closed drawer session in the selected period.
- **Today / This Month** filter toggle.
- Columns: Status (✓ / –), Date with time, Shift name (derived from Shift table), Opener, Tot. Accountable, Actual.
- **Actual column editable** — select a row, click **Edit Actual Amount** to enter the counted cash via a numeric keypad dialog; saves to `DrawerPullReport.cashToDeposit`.
- **Show Detail** button — pops a modal with the full breakdown for the selected session.
- Live open-drawer row shown at the top with status "Open".
- Grid auto-refreshes every 2 minutes; manual ⟳ Refresh button.

### Drawer Status
- Shows **Drawer is Open** or **Drawer is Closed** state.
- **Open state**: live drawer-pull report (Net Sales, Tax, Tips, Cash/Card receipts, Drawer Accountable, Cash to Deposit).
- **Closed state**: "Drawer is Closed" message only — no stale numbers.
- Action buttons change by state: Open Drawer (closed) ↔ Close Drawer + Drawer Bleed + Payout + Print (open).
- **Drawer Bleed / Payout guard**: amount cannot exceed current drawer balance — shows "Cash withdrawal cannot be more than cash drawer balance."
- **Print button**: prints the current drawer pull report to the configured printer.

### Card Transactions
- Embeds the existing Authorise / Settle / Void / Refund / Batch-Close flow directly inside the tab.

### Tips Payment
- Embedded criteria form: From date, To date, Server dropdown — all baseline-aligned.
- **OK** loads the server tips cashout report inline (summary HTML + detail table).
- **Pay Tips** (green) marks all unpaid tips for the selected server as paid and deducts from drawer balance.

---

## Cash Drawer Workflow

### Drawer Status Dialog (standalone)
- Full-screen modal with dimmed backdrop replaces the old Yes/No nag.
- **Closed state**: user dropdown (clocked-in users with Drawer Assignment permission), opening amount, numeric keypad, Open Drawer button.
- **Open state**: Opened-at time, cashier, opening balance, current balance, Dismiss + Close Drawer buttons.
- Close Drawer generates a full drawer-pull report and prints it.
- **Drawer Shift label**: stamped at open time as `<ShiftName> <serial>` (e.g., "Morning 02"), derived from the Shift table and a count of today's prior sessions.
- Shift label stored in `TERMINAL_PROPERTIES` — no schema change.

---

## Back Office

### Sidebar Navigation
- Section header fonts now **Bold 14pt Black** — previously faded MUTED gray.
- Headers remain black in both collapsed and expanded states.

### Explorers — Master-Detail Split Layout
- **Order Types**: top half grid, bottom half inline edit form with three sections (Identity & Ticket Setup, Workflow & Payment, Display Options). Click to select, edit, Save/Reset/New.
- **Currencies**: enlarged dialog (80% of parent), split grid + form with properly aligned 34 px-height inputs (Name 260 px, Code 120 px, Symbol/Rate 100–140 px).
- **User Types**: split grid + 3-column permission grid (Ticket Permissions | Admin & Manager Permissions | Other Permissions). Select-all / Select-none per column.

### Configuration Dialog
- Dialog enlarged 50% (1024×700 → 1536×1050).
- **Terminal Configuration**: two-column grouped layout (Terminal Identity + Display & UI left; Session & Ordering Behavior + Maintenance right). Cash Drawer section removed — managed via Peripheral tab. Barcode/Kitchen-print options moved to Print tab.

### Other Functions Screen
- Trimmed to **Back Office** and **Kitchen Display** only.
- All cash/drawer/tips/card-txn functions moved to the new Cash & Card Management dialog.

---

## Logging / Security

- **Log4j 1.x removed** — replaced by `log4j-over-slf4j` 2.0.13 + `logback-classic` 1.3.14.  
  No behavioral change; scanner false-positives on log4j are eliminated.

---

## Payment / Credit Card

- **Authorize.Net** — updated and tested against Sandbox; supports US, Canada, UK, Australia.
- **New Card Entry Dialog** — three tabs (Keyed / Swipe / Auth Code) with network detection and "Try Dummy Test Card" button in sandbox mode.

---

## Training Mode

- Toggle now triggers a full restart instead of a live hot-swap.
- `Restaurant.getName()` returns "Training Restaurant" when training mode is active.
- Login-screen checkbox shows a "Restart Required" confirmation.

---

## UI & Theming

- **Button Style configuration** — choose Classic or Accent with 12 preset colors and per-item accent override via `ItemAccentDialog`.
- **Material icon painter** — all 30 food category icon keys now resolve to SVG paths (aliases cover pizza → local_pizza, burger → lunch_dining, etc.).
- **Footer**: updated to "A Product of OROCUBE LLC · Since 2008".
- **License Dialog**: white-background scroll pane, tracking URLs with `?ref=floreantpos2`.

---

## New Source Files

| File | Purpose |
|------|---------|
| `ui/dialog/DrawerStatusDialog.java` | Full-screen drawer open/close modal with numeric keypad |
| `ui/dialog/CashCardManagementDialog.java` | Five-tab Cash & Card Management dialog |
| `main/TrainingMode.java` | Training-mode preference persistence |
| `bo/ui/BackOfficeSidebarPanel.java` | Responsive collapsible back-office sidebar |
| `swing/CardPosButtonUI.java` | Card-style ButtonUI with shadow and hover states |
| `swing/ToggleSwitchButton.java` | iOS-style pill toggle component |
| `swing/ButtonStyleConfig.java` | Button style preset and accent color registry |
| `swing/ButtonStyleDialog.java` | Operator-facing button-style chooser |
| `swing/ItemAccentDialog.java` | Per-item accent color picker |
| `swing/MaterialIconPainter.java` | Google Material Symbols SVG renderer |
| `config/ui/ButtonStyleConfigurationView.java` | Back-office button style configuration |
| `bo/actions/EditButtonStyleAction.java` | Open button style editor action |
| `bo/actions/MenuJsonExportAction.java` | Export menu to JSON |
| `bo/actions/MenuJsonImportAction.java` | Import menu from JSON |
| `ui/views/payment/CardEntryDialog.java` | Unified card-entry dialog (keyed/swipe/auth-code) |
| `resources/logback.xml` | Logback runtime configuration |

---

## Build & Run

```bash
mvn package -DskipTests
cd target/floreant-2.0
java -jar floreantpos.jar
```

JDK 8 or newer · Maven 3.6+ · Tested on Windows 11 and Ubuntu 22.04.

---

## Known Limitations (Beta)

- Authorize.Net tested against Sandbox only — verify against live credentials before production.
- Multi-Tab toggle in Back Office resets to OFF on restart (in-memory only).
- Sales Balance Report — "Previous Sale (Before Drawer Reset)" option may show an error if no drawer-pull data exists for the selected period; stack trace visible in `output.log`.
- Button Style Accent mode finalized for order screen; kitchen display and report views planned for next release.
