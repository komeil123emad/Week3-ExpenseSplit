package com.example.myapplication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.Expense
import com.example.myapplication.model.Member
import com.example.myapplication.model.transfers
import com.example.myapplication.model.balances
import com.example.myapplication.model.totalExpenses
import com.example.myapplication.ui.theme.MyApplicationTheme
import java.util.UUID

/** Inline error helper: shows an error message near the offending field. */
@Composable
private fun FieldError(message: String?) {
    if (!message.isNullOrBlank()) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

/** Persian/toman money formatting with thousand separators. */
internal fun formatToman(amount: Long): String =
    String.format("%,d", amount) + " تومان"

/**
 * Main screen of the ExerciseSplit app:
 * 1) add members to the group,
 * 2) register an expense (title, payer, amount, participants),
 * 3) receipt with total and who pays whom.
 */
@Composable
fun GroupScreen(modifier: Modifier = Modifier) {
    // ---- Group members ----
    val members = remember { mutableStateListOf<Member>() }

    var memberName by rememberSaveable { mutableStateOf("") }
    var memberNameError by rememberSaveable { mutableStateOf<String?>(null) }

    // ---- Expense form ----
    var expenseTitle by rememberSaveable { mutableStateOf("") }
    var expenseTitleError by rememberSaveable { mutableStateOf<String?>(null) }
    var payerId by rememberSaveable { mutableStateOf<String?>(null) }
    var payerError by rememberSaveable { mutableStateOf<String?>(null) }
    var amountText by rememberSaveable { mutableStateOf("") }
    var amountError by rememberSaveable { mutableStateOf<String?>(null) }
    val participants = remember { mutableStateListOf<String>() }
    var participantsError by rememberSaveable { mutableStateOf<String?>(null) }

    val expenses = remember { mutableStateListOf<Expense>() }

    fun addMember() {
        val name = memberName.trim()
        if (name.isEmpty()) {
            memberNameError = "نام عضو را خالی بگذارید؛ لطفاً نام وارد کنید."
            return
        }
        members.add(Member(id = UUID.randomUUID().toString(), name = name))
        memberName = ""
        memberNameError = null
    }

    fun addExpense() {
        var valid = true
        val title = expenseTitle.trim()
        if (title.isEmpty()) {
            expenseTitleError = "عنوان هزینه را وارد کنید."
            valid = false
        } else {
            expenseTitleError = null
        }

        val payer = payerId
        if (payer == null || members.none { it.id == payer }) {
            payerError = if (members.isEmpty()) {
                "اول عضو گروه اضافه کنید."
            } else {
                "پرداخت‌کننده را از میان اعضا انتخاب کنید."
            }
            valid = false
        } else {
            payerError = null
        }

        val amount = amountText.trim().toLongOrNull()
        when {
            amountText.isBlank() -> {
                amountError = "مبلغ را وارد کنید."
                valid = false
            }
            amount == null || amount <= 0L -> {
                amountError = "مبلغ باید عدد صحیح مثبت (تومان) باشد."
                valid = false
            }
            else -> amountError = null
        }

        if (participants.isEmpty()) {
            participantsError = "حداقل یک نفر از افراد سهیم را انتخاب کنید."
            valid = false
        } else {
            participantsError = null
        }

        if (!valid) return
        // A payer that is not a participant still keeps their balance valid.
        expenses.add(
            Expense(
                id = UUID.randomUUID().toString(),
                title = title,
                payerId = payer!!,
                amount = amount!!,
                participantIds = participants.toList(),
            )
        )
        expenseTitle = ""
        amountText = ""
        participants.clear()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // ================= 1) Add members =================
        SectionCard(title = "گروه") {
            Text(
                "اعضای گروه را اضافه کنید.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = memberName,
                    onValueChange = {
                        memberName = it
                        memberNameError = null
                    },
                    label = { Text("نام عضو") },
                    singleLine = true,
                    isError = memberNameError != null,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Button(onClick = ::addMember) { Text("افزودن") }
            }
            FieldError(memberNameError)
            if (members.isEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "هنوز عضوی ثبت نشده است.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    members.forEach { member ->
                        FilterChip(
                            selected = true,
                            onClick = {},
                            label = { Text(member.name) },
                        )
                    }
                }
            }
        }

        // ================= 2) Expense form =================
        SectionCard(title = "ثبت هزینه") {
            OutlinedTextField(
                value = expenseTitle,
                onValueChange = {
                    expenseTitle = it
                    expenseTitleError = null
                },
                label = { Text("عنوان هزینه") },
                singleLine = true,
                isError = expenseTitleError != null,
                modifier = Modifier.fillMaxWidth(),
            )
            FieldError(expenseTitleError)

            // Payer picker: one of the group members.
            Text(
                "پرداخت‌کننده:",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = 8.dp),
            )
            if (members.isEmpty()) {
                Text(
                    "برای انتخاب پرداخت‌کننده اول عضو اضافه کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    members.forEach { member ->
                        FilterChip(
                            selected = payerId == member.id,
                            onClick = {
                                payerId = member.id
                                payerError = null
                            },
                            label = { Text(member.name) },
                        )
                    }
                }
            }
            FieldError(payerError)

            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    amountError = null
                },
                label = { Text("مبلغ (تومان)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = amountError != null,
                modifier = Modifier.fillMaxWidth(),
            )
            FieldError(amountError)

            // Participants: the people who share the expense.
            Text(
                "افراد سهیم (حداقل یک نفر):",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = 8.dp),
            )
            if (members.isEmpty()) {
                Text(
                    "برای انتخاب سهیم‌ها اول عضو اضافه کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    members.forEach { member ->
                        FilterChip(
                            selected = participants.contains(member.id),
                            onClick = {
                                if (participants.contains(member.id)) {
                                    participants.remove(member.id)
                                } else {
                                    participants.add(member.id)
                                }
                                participantsError = null
                            },
                            label = { Text(member.name) },
                        )
                    }
                }
            }
            FieldError(participantsError)

            Button(
                onClick = ::addExpense,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("ثبت هزینه")
            }
        }

        // ================= Registered expenses =================
        if (expenses.isNotEmpty()) {
            SectionCard(title = "هزینه‌های ثبت‌شده") {
                expenses.forEach { expense ->
                    val payerName = members.firstOrNull { it.id == expense.payerId }?.name ?: "?"
                    val participantsText = expense.participantIds
                        .mapNotNull { id -> members.firstOrNull { it.id == id }?.name }
                        .joinToString("، ")
                    Text(
                        "${expense.title} — ${formatToman(expense.amount)}",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        "پرداخت‌کننده: $payerName | سهیم‌ها: $participantsText",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    HorizontalDivider(Modifier.padding(vertical = 4.dp))
                }
            }
        }

        // ================= 3) Receipt =================
        ReceiptSection(members = members.toList(), expenses = expenses.toList())
    }
}

@Composable
private fun ReceiptSection(
    members: List<Member>,
    expenses: List<Expense>,
    modifier: Modifier = Modifier,
) {
    SectionCard(title = "رسید") {
        if (members.isEmpty()) {
            Text(
                "گروه خالی است؛ برای دیدن رسید اول عضو اضافه کنید.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@SectionCard
        }

        Text(
            "جمع هزینه‌ها: ${formatToman(totalExpenses(expenses))}",
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(8.dp))

        if (expenses.isEmpty()) {
            // No expenses: every member simply shows zero.
            Text("در حال حاضر هیچ هزینه‌ای ثبت نشده است.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(4.dp))
            members.forEach { member ->
                Row(Modifier.fillMaxWidth()) {
                    Text(member.name, Modifier.weight(1f))
                    Text(formatToman(0L))
                }
            }
            return@SectionCard
        }

        // Net balance of each member.
        Text("مانده هر عضو (مثبت: طلبکار، منفی: بدهکار):", style = MaterialTheme.typography.labelLarge)
        balances(members, expenses).forEach { (id, value) ->
            val name = members.firstOrNull { it.id == id }?.name ?: "?"
            Row(Modifier.fillMaxWidth()) {
                Text(name, Modifier.weight(1f))
                Text(formatToman(value))
            }
        }

        Spacer(Modifier.height(8.dp))
        Text("تسویه حساب:", style = MaterialTheme.typography.labelLarge)
        val list = transfers(members, expenses)
        if (list.isEmpty()) {
            Text("همه حساب‌ها تسویه است.", style = MaterialTheme.typography.bodyMedium)
        } else {
            list.forEach { transfer ->
                val from = members.firstOrNull { it.id == transfer.fromId }?.name ?: "?"
                val to = members.firstOrNull { it.id == transfer.toId }?.name ?: "?"
                Text(
                    "$from باید ${formatToman(transfer.amount)} به $to بدهد.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GroupScreenPreview() {
    MyApplicationTheme {
        Surface {
            GroupScreen()
        }
    }
}
