package ir.daniel.modiriatmali

import android.content.Context
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class FinanceDbTransactionTest {
    private lateinit var context: Context
    private lateinit var db: FinanceDb

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("finance.db")
        db = FinanceDb(context)
    }

    @After
    fun tearDown() {
        db.close()
        context.deleteDatabase("finance.db")
    }


    @Test
    fun budgetAlertsRejectInvalidTypesAndDurationsAndSilentNeverVibrates() {
        assertTrue(!db.addBudgetAlert(50, "نوع ناشناخته", 5, true))
        assertTrue(!db.addBudgetAlert(50, "صدا", 0, true))
        assertTrue(!db.addBudgetAlert(50, "صدا", 61, true))

        assertTrue(db.addBudgetAlert(65, "بی‌صدا", 5, true))
        val alert = db.getBudgetAlerts().first { it.percentage == 65 }
        assertEquals("بی‌صدا", alert.alertType)
        assertTrue(!alert.vibration)
        assertEquals(5, alert.durationSeconds)
    }

    @Test
    fun budgetAlertUpdateRejectsInvalidValuesWithoutChangingSavedAlert() {
        assertTrue(db.addBudgetAlert(66, "صدا", 5, true))
        val original = db.getBudgetAlerts().first { it.percentage == 66 }

        assertTrue(!db.updateBudgetAlert(original.copy(alertType = "نامعتبر")))
        assertTrue(!db.updateBudgetAlert(original.copy(durationSeconds = 90)))

        val unchanged = db.getBudgetAlerts().first { it.id == original.id }
        assertEquals(original.alertType, unchanged.alertType)
        assertEquals(original.durationSeconds, unchanged.durationSeconds)
        assertEquals(original.vibration, unchanged.vibration)
    }

    @Test
    fun invalidTransactionsAreRejectedAtDatabaseBoundary() {
        db.add("هزینه", 0L, "خوراک", "مبلغ صفر")
        db.add("درآمد", -500L, "حقوق", "مبلغ منفی")
        db.add("انتقال", 50000L, "متفرقه", "نوع نامعتبر")
        db.add("درآمد", 50000L, "   ", "دسته خالی")

        assertTrue(db.all().isEmpty())
        assertTrue(db.getTransactionAuditLogs().isEmpty())
        assertTrue(db.getNotifications().isEmpty())
    }

    @Test
    fun invalidTransactionUpdateLeavesOriginalDataUnchanged() {
        db.add("هزینه", 70000L, "خوراک", "ناهار")
        val original = db.all().single()

        db.update(original.copy(amount = 0L))
        db.update(original.copy(amount = -1L))
        db.update(original.copy(category = "   "))

        val unchanged = db.all().single()
        assertEquals(original.amount, unchanged.amount)
        assertEquals(original.category, unchanged.category)
        assertEquals(original.note, unchanged.note)
        assertTrue(db.getTransactionAuditLogs().size == 1)
        assertTrue(db.getNotifications().size == 1)
    }

    @Test
    fun addStoresTransactionAuditAndNotificationTogether() {
        db.add("درآمد", 125000L, "حقوق", "حقوق ماهانه")

        val transaction = db.all().single()
        val audit = db.getTransactionAuditLogs().single()
        val notification = db.getNotifications().single()

        assertEquals("درآمد", transaction.type)
        assertEquals(125000L, transaction.amount)
        assertEquals("ثبت", audit.action)
        assertEquals(125000L, audit.newAmount)
        assertEquals("حقوق", audit.newCategory)
        assertEquals("درآمد جدید ثبت شد", notification.title)
    }

    @Test
    fun transactionAuditAndNotificationSurviveDatabaseReopen() {
        db.add("درآمد", 310000L, "پروژه", "دستمزد پروژه")

        db.close()
        db = FinanceDb(context)

        val transaction = db.all().single()
        val audit = db.getTransactionAuditLogs().single()
        val notification = db.getNotifications().single()

        assertEquals("درآمد", transaction.type)
        assertEquals(310000L, transaction.amount)
        assertEquals("پروژه", transaction.category)
        assertEquals("دستمزد پروژه", transaction.note)
        assertEquals("ثبت", audit.action)
        assertEquals(310000L, audit.newAmount)
        assertEquals("پروژه", audit.newCategory)
        assertEquals("درآمد جدید ثبت شد", notification.title)
    }

    @Test
    fun updateStoresOldAndNewValuesAndNotification() {
        db.add("هزینه", 40000L, "خوراک", "ناهار")
        val original = db.all().single()

        db.update(original.copy(amount = 55000L, category = "رفت‌وآمد", note = "تاکسی"))

        val updated = db.all().single()
        val audit = db.getTransactionAuditLogs().first()
        val notification = db.getNotifications().first()

        assertEquals(55000L, updated.amount)
        assertEquals("رفت‌وآمد", updated.category)
        assertEquals(40000L, audit.oldAmount)
        assertEquals(55000L, audit.newAmount)
        assertEquals("خوراک", audit.oldCategory)
        assertEquals("رفت‌وآمد", audit.newCategory)
        assertEquals("تراکنش ویرایش شد", notification.title)
    }

    @Test
    fun deleteStoresAuditAndNotificationAndRemovesTransaction() {
        db.add("هزینه", 70000L, "خرید", "خرید روزانه")
        val transaction = db.all().single()

        db.delete(transaction.id)

        assertTrue(db.all().isEmpty())
        val audit = db.getTransactionAuditLogs().first()
        assertEquals("حذف", audit.action)
        assertEquals(70000L, audit.oldAmount)
        assertEquals("خرید", audit.oldCategory)
        assertEquals("تراکنش حذف شد", db.getNotifications().first().title)
    }

    @Test
    fun fullTransactionLifecycleKeepsAuditAndNotificationsInOrder() {
        db.add("درآمد", 200000L, "فروش", "فروش وسیله")
        val created = db.all().single()

        db.update(
            created.copy(
                amount = 175000L,
                category = "درآمد متفرقه",
                note = "اصلاح مبلغ فروش"
            )
        )
        db.delete(created.id)

        assertTrue(db.all().isEmpty())

        val audits = db.getTransactionAuditLogs()
        assertEquals(3, audits.size)
        assertEquals(listOf("حذف", "ویرایش", "ثبت"), audits.map { it.action })

        val editAudit = audits[1]
        assertEquals(200000L, editAudit.oldAmount)
        assertEquals(175000L, editAudit.newAmount)
        assertEquals("فروش", editAudit.oldCategory)
        assertEquals("درآمد متفرقه", editAudit.newCategory)
        assertEquals("فروش وسیله", editAudit.oldNote)
        assertEquals("اصلاح مبلغ فروش", editAudit.newNote)
        assertEquals("درآمد", editAudit.transactionType)

        val notifications = db.getNotifications()
        assertEquals(3, notifications.size)
        assertEquals(
            listOf("تراکنش حذف شد", "تراکنش ویرایش شد", "درآمد جدید ثبت شد"),
            notifications.map { it.title }
        )
    }

    @Test
    fun updateChangesOnlyEditableFieldsAndKeepsOriginalTypeAndDate() {
        db.add("درآمد", 260000L, "حقوق", "حقوق آذر")
        val original = db.all().single()

        db.update(
            original.copy(
                type = "هزینه",
                amount = 245000L,
                category = "درآمد متفرقه",
                note = "اصلاح توضیحات",
                date = "1405/01/01 00:00"
            )
        )

        val updated = db.all().single()
        val audit = db.getTransactionAuditLogs().first()

        assertEquals("درآمد", updated.type)
        assertEquals(original.date, updated.date)
        assertEquals(245000L, updated.amount)
        assertEquals("درآمد", audit.transactionType)
        assertEquals(original.date, audit.transactionDate)
        assertEquals("حقوق", audit.oldCategory)
        assertEquals("درآمد متفرقه", audit.newCategory)
        assertEquals("تراکنش ویرایش شد", db.getNotifications().first().title)
    }

    @Test
    fun updatingUnknownIdDoesNotCreateAuditOrNotification() {
        db.update(
            MoneyTransaction(
                id = 999999L,
                type = "هزینه",
                amount = 45000L,
                category = "آزمایشی",
                note = "نباید ثبت شود",
                date = "1405/09/12"
            )
        )

        assertTrue(db.all().isEmpty())
        assertTrue(db.getTransactionAuditLogs().isEmpty())
        assertTrue(db.getNotifications().isEmpty())
    }

    @Test
    fun deletingUnknownIdDoesNotCreateAuditOrNotification() {
        db.delete(999999L)

        assertTrue(db.all().isEmpty())
        assertTrue(db.getTransactionAuditLogs().isEmpty())
        assertTrue(db.getNotifications().isEmpty())
    }

    @Test
    fun duplicateSmsFingerprintIsStoredOnlyOnce() {
        val firstId = db.addPendingSms(
            bankName = "ملی",
            type = "هزینه",
            amount = 85000L,
            receivedAt = 1764800000000L,
            fingerprint = "same-fingerprint"
        )
        val duplicateId = db.addPendingSms(
            bankName = "ملی",
            type = "هزینه",
            amount = 85000L,
            receivedAt = 1764800000000L,
            fingerprint = "same-fingerprint"
        )

        assertTrue(firstId > 0L)
        assertEquals(-1L, duplicateId)
        assertEquals(1, db.getPendingSms().size)
        assertEquals(firstId, db.getPendingSms().single().id)
    }

    @Test
    fun differentSmsFingerprintsAreStoredSeparately() {
        db.addPendingSms(
            bankName = "ملی",
            type = "هزینه",
            amount = 85000L,
            receivedAt = 1764800000000L,
            fingerprint = "fingerprint-one"
        )
        db.addPendingSms(
            bankName = "مهر ایران",
            type = "درآمد",
            amount = 120000L,
            receivedAt = 1764800001000L,
            fingerprint = "fingerprint-two"
        )

        val pending = db.getPendingSms()
        assertEquals(2, pending.size)
        assertEquals(setOf("ملی", "مهر ایران"), pending.map { it.bankName }.toSet())
    }

    @Test
    fun invalidPendingSmsIsRejectedWithoutDatabaseInsert() {
        val invalidAmountId = db.addPendingSms(
            bankName = "ملی",
            type = "هزینه",
            amount = 0L,
            receivedAt = 1764800000000L,
            fingerprint = "invalid-amount"
        )
        val invalidTypeId = db.addPendingSms(
            bankName = "ملی",
            type = "انتقال",
            amount = 50000L,
            receivedAt = 1764800000000L,
            fingerprint = "invalid-type"
        )

        assertEquals(-1L, invalidAmountId)
        assertEquals(-1L, invalidTypeId)
        assertTrue(db.getPendingSms().isEmpty())
    }


    @Test
    fun savingsGoalValidatesInputsTracksProgressAndNotifiesCompletion() {
        assertTrue(!db.addSavingsGoal("   ", 100000L))
        assertTrue(!db.addSavingsGoal("سفر", 0L))
        assertTrue(db.addSavingsGoal("سفر", 500000L))

        val goal = db.getSavingsGoals().single()
        assertEquals("سفر", goal.title)
        assertEquals(500000L, goal.target)
        assertEquals(0L, goal.saved)

        assertTrue(!db.updateSavingsAmount(goal.id, -1L))
        assertEquals(0L, db.getSavingsGoals().single().saved)
        assertTrue(db.updateSavingsAmount(goal.id, 200000L))
        assertEquals(200000L, db.getSavingsGoals().single().saved)
        assertEquals("پس‌انداز به‌روزرسانی شد", db.getNotifications().first().title)

        assertTrue(db.updateSavingsAmount(goal.id, 500000L))
        assertEquals("هدف پس‌انداز تکمیل شد 🎉", db.getNotifications().first().title)
        assertTrue(!db.updateSavingsAmount(999999L, 1000L))
    }

    @Test
    fun debtPaymentsRejectOverpaymentAndNotifySettlement() {
        assertTrue(!db.addDebt("   ", "له", 100000L, ""))
        assertTrue(!db.addDebt("علی", "له", 0L, ""))
        assertTrue(db.addDebt("علی", "له", 300000L, "قرض"))

        val debt = db.getDebts().single()
        assertEquals("علی", debt.person)
        assertEquals(300000L, debt.amount)
        assertEquals(0L, debt.paid)

        assertTrue(db.updateDebtPaid(debt.id, 100000L))
        assertEquals(100000L, db.getDebts().single().paid)
        assertEquals("پرداخت بدهی ثبت شد", db.getNotifications().first().title)

        assertTrue(!db.updateDebtPaid(debt.id, 350000L))
        assertEquals(100000L, db.getDebts().single().paid)

        assertTrue(db.updateDebtPaid(debt.id, 300000L))
        assertEquals("قرض و بدهی تسویه شد", db.getNotifications().first().title)
        assertTrue(!db.updateDebtPaid(999999L, 1000L))
    }

    @Test
    fun budgetAlertsValidateThresholdsAndTrackDailyTrigger() {
        assertTrue(!db.addBudgetAlert(0))
        assertTrue(!db.addBudgetAlert(101))
        assertTrue(!db.addBudgetAlert(60, alertType = "بی‌صدا", durationSeconds = 0))
        assertTrue(db.addBudgetAlert(60, alertType = "بی‌صدا", durationSeconds = 5))

        val added = db.getBudgetAlerts().first { it.percentage == 60 }
        assertEquals(5, added.durationSeconds)
        assertTrue(added.enabled)

        assertTrue(db.getBudgetAlertsForPercentage(60, "1405/09/13").any { it.id == added.id })
        assertTrue(db.markBudgetAlertTriggered(added.id, "1405/09/13"))
        assertTrue(db.getBudgetAlertsForPercentage(60, "1405/09/13").none { it.id == added.id })
        assertTrue(db.getBudgetAlertsForPercentage(60, "1405/09/14").any { it.id == added.id })

        assertTrue(db.setBudgetAlertEnabled(added.id, false))
        assertTrue(db.getBudgetAlertsForPercentage(100, "1405/09/14").none { it.id == added.id })
        assertTrue(db.deleteBudgetAlert(added.id))
    }

}
