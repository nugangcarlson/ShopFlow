package com.example

import org.junit.Assert.assertEquals
import org.junit.Test

class ShopFlowUnitTest {

    @Test
    fun testSaleTotalCalculation() {
        val unitPrice1 = 1300.0
        val qty1 = 2
        val unitPrice2 = 1000.0
        val qty2 = 1

        val total = (unitPrice1 * qty1) + (unitPrice2 * qty2)
        assertEquals(3600.0, total, 0.01)
    }

    @Test
    fun testCashChangeCalculation() {
        val totalAmount = 2600.0
        val amountPaid = 5000.0

        val change = (amountPaid - totalAmount).coerceAtLeast(0.0)
        assertEquals(2400.0, change, 0.01)
    }

    @Test
    fun testStockDeduction() {
        val initialStock = 20
        val soldQty = 2

        val remainingStock = initialStock - soldQty
        assertEquals(18, remainingStock)
    }

    @Test
    fun testStockRestorationOnReturn() {
        val currentStock = 18
        val returnedQty = 1

        val restoredStock = currentStock + returnedQty
        assertEquals(19, restoredStock)
    }

    @Test
    fun testDebtBalanceCalculation() {
        val originalDebt = 1300.0
        val paymentReceived = 500.0

        val newBalance = (originalDebt - paymentReceived).coerceAtLeast(0.0)
        assertEquals(800.0, newBalance, 0.01)
    }
}
