package com.example.myapplication.model

/**
 * Domain model for the ExpenseSplit (تقسیم هزینه) exercise — Week 3.
 *
 * A group has members. Members register expenses (title, payer, amount in
 * تومان, and the set of participants who share the cost). The receipt
 * shows the total and who should pay whom to settle all debts.
 */

data class Member(
    val id: String,
    val name: String,
)

data class Expense(
    val id: String,
    val title: String,
    val payerId: String,
    val amount: Long,
    val participantIds: List<String>,
) {
    init {
        require(amount > 0L) { "amount must be positive" }
        require(participantIds.isNotEmpty()) { "at least one participant is required" }
    }
}

/** One payment suggestion: [fromId] owes [toId] [amount] tomans. */
data class Transfer(
    val fromId: String,
    val toId: String,
    val amount: Long,
)

/**
 * Splits [amount] evenly among [n] participants. When it does not divide
 * evenly the remainder (1 تومان pieces) is handed to the first participants
 * so the parts always sum exactly to [amount].
 */
fun splitAmount(amount: Long, n: Int): List<Long> {
    require(n > 0)
    val base = amount / n
    val rest = (amount % n).toInt()
    return List(n) { i -> base + if (i < rest) 1L else 0L }
}

/** Net balance per member: paid amount minus their share of every expense. */
fun balances(members: List<Member>, expenses: List<Expense>): Map<String, Long> {
    val byId = members.associateBy { it.id }
    val result = mutableMapOf<String, Long>()
    members.forEach { result[it.id] = 0L }
    expenses.forEach { expense ->
        val participants = expense.participantIds.filter { byId.containsKey(it) }
        if (participants.isEmpty()) return@forEach
        result[expense.payerId] = (result[expense.payerId] ?: 0L) + expense.amount
        splitAmount(expense.amount, participants.size).forEachIndexed { index, share ->
            result[participants[index]] = (result[participants[index]] ?: 0L) - share
        }
    }
    return result
}

/**
 * Greedy debt simplification: repeatedly move the largest possible payment
 * from the biggest debtor to the biggest creditor until everyone is even.
 */
fun transfers(members: List<Member>, expenses: List<Expense>): List<Transfer> {
    val balance = balances(members, expenses).toMutableMap()
    val result = mutableListOf<Transfer>()
    while (true) {
        val debtor = balance.entries.filter { it.value < 0L }.maxByOrNull { it.value }?.key ?: break
        val creditor = balance.entries.filter { it.value > 0L }.maxByOrNull { it.value }?.key ?: break
        val amount = minOf(-balance.getValue(debtor), balance.getValue(creditor))
        if (amount > 0L) {
            result += Transfer(debtor, creditor, amount)
            balance[debtor] = balance.getValue(debtor) + amount
            balance[creditor] = balance.getValue(creditor) - amount
        } else {
            break
        }
    }
    return result
}

fun totalExpenses(expenses: List<Expense>): Long = expenses.sumOf { it.amount }