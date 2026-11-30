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
package com.floreantpos.extension;

import com.floreantpos.model.KitchenTicket;
import com.floreantpos.model.Printer;
import com.floreantpos.model.Ticket;

/**
 * A plugin that takes over kitchen ticket printing, or receives kitchen tickets for a kitchen display.
 * <p>
 * Called once per kitchen ticket and printer, inside "send to kitchen". The POS still saves the kitchen ticket
 * whatever the plugin returns.
 */
public interface KitchenPrintPlugin extends FloreantPlugin {

	/**
	 * @param kitchenTicket the kitchen ticket about to be saved (items not yet sent for this printer)
	 * @param ticket the order it belongs to
	 * @param printer the kitchen printer (virtual printer = station, and its device name)
	 * @return the outcome; or {@code null} to let the POS print it the usual way
	 */
	PrintResult printKitchenTicket(KitchenTicket kitchenTicket, Ticket ticket, Printer printer);
}
