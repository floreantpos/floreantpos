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
package com.floreantpos.ui.ticket;

import java.util.List;
import java.util.Map;

import com.floreantpos.model.ITicketItem;
import com.floreantpos.model.Ticket;
import com.floreantpos.model.TicketItem;
import com.floreantpos.model.TicketItemCookingInstruction;
import com.floreantpos.model.TicketItemDiscount;
import com.floreantpos.model.TicketItemModifier;
import com.floreantpos.util.DiscountUtil;

public class TicketItemRowCreator {

	public static void calculateTicketRows(Ticket ticket, Map<String, ITicketItem> tableRows) {
		calculateTicketRows(ticket, tableRows, true, true, true);
	}

	public static void calculateTicketRows(Ticket ticket, Map<String, ITicketItem> tableRows, boolean includeModifiers, boolean includeAddOns,
			boolean includeCookingInstructions) {
		calculateTicketRows(ticket, tableRows, true, true, true, true);
	}

	public static void calculateTicketRows(Ticket ticket, Map<String, ITicketItem> tableRows, boolean includeModifiers, boolean includeAddOns,
			boolean includeCookingInstructions, boolean includeDiscounts) {
		tableRows.clear();

		int rowNum = 0;

		if (ticket == null || ticket.getTicketItems() == null)
			return;

		List<TicketItem> ticketItems = ticket.getTicketItems();
		for (TicketItem ticketItem : ticketItems) {

			ticketItem.setTableRowNum(rowNum);
			tableRows.put(String.valueOf(rowNum), ticketItem);
			rowNum++;

			if (includeDiscounts) {
				rowNum = includeDiscounts(ticketItem, tableRows, rowNum);
			}

			if (includeModifiers) {
				rowNum = includeModifiers(ticketItem, tableRows, rowNum, false);
			}

			if (includeAddOns) {
				rowNum = includeAddOns(ticketItem, tableRows, rowNum);
			}

			if (includeCookingInstructions) {
				rowNum = includeCookintInstructions(ticketItem, tableRows, rowNum);
			}
		}
	}

	/**
	 * Rows grouped by seat, for viewing a ticket. Seat marker lines are left out. When any item has a seat, each seat
	 * that has items gets one header row (a transient TicketItem with treatAsSeat set, seat 0 named "Shared"),
	 * followed by its items. Without seats it is the plain list.
	 */
	public static void calculateTicketRowsBySeat(Ticket ticket, Map<String, ITicketItem> tableRows) {
		tableRows.clear();
		if (ticket == null || ticket.getTicketItems() == null)
			return;

		java.util.TreeMap<Integer, java.util.List<TicketItem>> bySeat = new java.util.TreeMap<Integer, java.util.List<TicketItem>>();
		boolean hasSeats = false;
		for (TicketItem ticketItem : ticket.getTicketItems()) {
			if (ticketItem.isTreatAsSeat())
				continue;
			int seat = ticketItem.getSeatNumber() == null ? 0 : ticketItem.getSeatNumber();
			if (seat > 0)
				hasSeats = true;
			java.util.List<TicketItem> list = bySeat.get(seat);
			if (list == null) {
				list = new java.util.ArrayList<TicketItem>();
				bySeat.put(seat, list);
			}
			list.add(ticketItem);
		}

		int rowNum = 0;
		for (Map.Entry<Integer, java.util.List<TicketItem>> entry : bySeat.entrySet()) {
			if (hasSeats) {
				TicketItem header = new TicketItem();
				header.setTreatAsSeat(true);
				header.setSeatNumber(entry.getKey());
				header.setName(entry.getKey() == 0 ? "Shared" : "Seat " + entry.getKey()); //$NON-NLS-1$ //$NON-NLS-2$
				tableRows.put(String.valueOf(rowNum++), header);
			}
			for (TicketItem ticketItem : entry.getValue()) {
				ticketItem.setTableRowNum(rowNum);
				tableRows.put(String.valueOf(rowNum++), ticketItem);
				rowNum = includeDiscounts(ticketItem, tableRows, rowNum);
				rowNum = includeModifiers(ticketItem, tableRows, rowNum, false);
				rowNum = includeAddOns(ticketItem, tableRows, rowNum);
				rowNum = includeCookintInstructions(ticketItem, tableRows, rowNum);
			}
		}
	}

	//	public static void calculateKitchenTicketRows(KitchenTicket ticket, Map<String, ITicketItem> tableRows) {
	//		tableRows.clear();
	//
	//		int rowNum = 0;
	//
	//		if (ticket == null || ticket.getTicketItems() == null)
	//			return;
	//
	//		List<TicketItem> ticketItems = ticket.getTicketItems();
	//		for (TicketItem ticketItem : ticketItems) {
	//
	//			ticketItem.setTableRowNum(rowNum);
	//			tableRows.put(String.valueOf(rowNum), ticketItem);
	//			rowNum++;
	//
	//			rowNum = includeModifiers(ticketItem, tableRows, rowNum, true);
	//			rowNum = includeCookintInstructions(ticketItem, tableRows, rowNum);
	//		}
	//	}

	private static int includeCookintInstructions(TicketItem ticketItem, Map<String, ITicketItem> tableRows, int rowNum) {
		List<TicketItemCookingInstruction> cookingInstructions = ticketItem.getCookingInstructions();
		if (cookingInstructions != null) {
			for (TicketItemCookingInstruction ticketItemCookingInstruction : cookingInstructions) {
				ticketItemCookingInstruction.setTableRowNum(rowNum);
				tableRows.put(String.valueOf(rowNum), ticketItemCookingInstruction);
				rowNum++;
			}
		}
		return rowNum;
	}

	private static int includeDiscounts(TicketItem ticketItem, Map<String, ITicketItem> tableRows, int rowNum) {
		TicketItemDiscount maxDiscount = DiscountUtil.getMaxDiscount(ticketItem.getDiscounts());
		if (maxDiscount != null) {
			tableRows.put(String.valueOf(rowNum), maxDiscount);
			rowNum++;
		}
		return rowNum;
	}

	private static int includeModifiers(TicketItem ticketItem, Map<String, ITicketItem> tableRows, int rowNum, boolean kitchenPrint) {
		//List<TicketItemModifierGroup> ticketItemModifierGroups = ticketItem.getTicketItemModifierGroups();
		//if (ticketItemModifierGroups != null) {
		//for (TicketItemModifierGroup ticketItemModifierGroup : ticketItemModifierGroups) {
		List<TicketItemModifier> ticketItemModifiers = ticketItem.getTicketItemModifiers();
		if (ticketItemModifiers != null && ticketItemModifiers.size() > 0) {
			//					if(ticketItemModifierGroup.isShowSectionName()) {
			//						//itemModifier.setTableRowNum(rowNum);
			//						tableRows.put(String.valueOf(rowNum++), ticketItemModifierGroup);
			//					}
			for (TicketItemModifier itemModifier : ticketItemModifiers) {

				if (kitchenPrint && (itemModifier.isPrintedToKitchen() || !itemModifier.isShouldPrintToKitchen())) {
					continue;
				}

				itemModifier.setTableRowNum(rowNum);
				tableRows.put(String.valueOf(rowNum), itemModifier);
				rowNum++;
				//					}
				//				}
			}
		}
		return rowNum;
	}

	private static int includeAddOns(TicketItem ticketItem, Map<String, ITicketItem> tableRows, int rowNum) {
		List<TicketItemModifier> ticketItemAddOns = ticketItem.getAddOns();
		if (ticketItemAddOns != null) {
			for (TicketItemModifier ticketItemDiscount : ticketItemAddOns) {
				ticketItemDiscount.setTableRowNum(rowNum);
				tableRows.put(String.valueOf(rowNum), ticketItemDiscount);
				rowNum++;
			}
		}
		return rowNum;
	}
}
