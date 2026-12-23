package com.example.myapplication

import com.example.myapplication.model.Expense
import com.example.myapplication.model.Member
import com.example.myapplication.model.balances
import com.example.myapplication.model.splitAmount
import com.example.myapplication.model.totalExpenses
import com.example.myapplication.model.transfers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettlementTest {

    private val ali = Member("1", "علی")
    private val nimam = Member("2", "نیما")
    private val sara = Member("3", "سارا")
    private val members = listOf(ali, nimam, sara)

    @Test
    fun splitAmountDistributesRemainder() {
        assertEquals(listOf(30_000L, 30_000L, 30_000L), splitAmount(90_000L, 3))
        // 100 / 3 -> 34 + 33 + 33 (remainder handed to first participants)
        assertEquals(listOf(34L, 33L, 33L), splitAmount(100L, 3))
        assertEquals(listOf(100L), splitAmount(100L, 1))
    }

    @Test
    fun balancesNetPaidMinusShare() {
        val expense = Expense("e1", "تاکسی", payerId = sara.id, amount = 90_000L, participantIds = members.map { it.id })
        val result = balances(members, listOf(expense))
        assertEquals(60_000L, result[sara.id]) // paid 90,000, own share 30,000
        assertEquals(-30_000L, result[ali.id])
        assertEquals(-30_000L, result[nimam.id])
    }

    @Test
    fun demoScenarioSaraReceivesFromBoth() {
        // Week-3 demo: taxi 90,000 paid by Sara for all three members.
        val expense = Expense("e1", "تاکسی", payerId = sara.id, amount = 90_000L, participantIds = members.map { it.id })
        val list = transfers(members, listOf(expense))
        assertEquals(2, list.size)
        val payers = list.map { it.fromId }.toSet()
        assertEquals(setOf(ali.id, nimam.id), payers)
        list.forEach {
            assertEquals(sara.id, it.toId)
            assertEquals(30_000L, it.amount)
        }
        assertEquals(90_000L, totalExpenses(listOf(expense)))
    }

    @Test
    fun settledGroupHasNoTransfers() {
        // Each member paid their own share: everything cancels out.
        val expenses = members.map { m ->
            Expense("e-${m.id}", "نوبت ${m.name}", payerId = m.id, amount = 10_000L, participantIds = listOf(m.id))
        }
        assertTrue(transfers(members, expenses).isEmpty())
    }

    @Test
    fun partialParticipantsSplitOnlyAmongThemselves() {
        val expense = Expense("e1", "شام", payerId = ali.id, amount = 100L, participantIds = listOf(ali.id, sara.id))
        val result = balances(members, listOf(expense))
        assertEquals(50L, result[ali.id]) // paid 100, own share 50 => +50
        assertEquals(-50L, result[sara.id])
        assertEquals(0L, result[nimam.id])
    }
}