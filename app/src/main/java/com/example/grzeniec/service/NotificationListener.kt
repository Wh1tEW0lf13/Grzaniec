package com.example.grzeniec.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.grzeniec.data.AppDatabase
import com.example.grzeniec.data.BudgetData
import com.example.grzeniec.data.SpendingEntity
import com.example.grzeniec.data.SpendingRepository
import com.example.grzeniec.domain.BankNotificationParser
import com.example.grzeniec.viewmodel.SpendingViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NotificationListener : NotificationListenerService()
{
    private val parser = BankNotificationParser()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val repository: SpendingRepository by lazy {
        val db = AppDatabase.getDatabase(applicationContext)
        SpendingRepository(
        dao = db.spendingDao(),
        routineDao = db.routineSpendingDao(),
        categoryDao = db.categoryDao(),
        budgetData = BudgetData(applicationContext))
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn == null) return

        val allowedBanks = setOf(
            "pl.pkobp.iko"
        )

        val packageName = sbn.packageName
        if(packageName !in allowedBanks)
        {
            Log.d("Notifications", "To nie bank!")   //do celów prezentacyjnych
            return
        }

        val notification = sbn.notification
        val extras = notification.extras

        val title = extras.getString(Notification.EXTRA_TITLE)
        val text = extras.getCharSequence(Notification.EXTRA_TEXT).toString()

        Log.d("NotifListener", "Aplikacja: $packageName | Tytuł: $title | Treść: $text")    //do celów prezentaacyjnych

        val spendingFromNotification = parser.parseAmount(text)
        if(spendingFromNotification!=null)
            serviceScope.launch{
                val newSpending = SpendingEntity(
                    name = "Bank",  //TODO ustawienie nazwy (Pewnie poprostu PKO, do dogadania)
                    amount = spendingFromNotification,
                    category = "Bank"   //TODO Ustawienie kategorii
                )
                repository.addSpending(newSpending)
            }
    }
}