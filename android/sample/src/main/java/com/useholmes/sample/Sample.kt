package com.useholmes.sample

import android.app.Activity
import android.app.AlertDialog
import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.useholmes.sdk.Holmes
import com.useholmes.sdk.holmesMask

/** A checkout with personal data on it, to see what a recording shows. */
class SampleApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val told = packageManager.getApplicationInfo(packageName, PackageManager.GET_META_DATA).metaData
        Holmes.start(this, told.getString("holmesKey")!!, told.getString("holmesHost")!!)
    }
}

/** Views: the fields are covered without being asked. */
class CartActivity : Activity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 160, 48, 48) }
        page.addView(TextView(this).apply { text = "Your cart"; textSize = 28f })
        page.addView(TextView(this).apply { text = "Linen shirt"; textSize = 18f })
        page.addView(field("jane.doe@example.com", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS))
        page.addView(field("+1 555 0100", InputType.TYPE_CLASS_PHONE))
        page.addView(field("SUMMER10", InputType.TYPE_CLASS_TEXT))
        page.addView(TextView(this).apply { text = "Hello Jane Doe"; textSize = 18f; holmesMask() })
        page.addView(Button(this).apply { text = "Place order"; isAllCaps = false; setOnClickListener { declined() } })
        setContentView(page)
    }

    private fun field(value: String, type: Int) = EditText(this).apply { inputType = type; setText(value) }

    private fun declined() {
        AlertDialog.Builder(this)
            .setTitle("Payment failed")
            .setMessage("Your card was declined")
            .setPositiveButton("Try again") { _, _ -> startActivity(Intent(this, ThanksActivity::class.java)) }
            .show()
    }
}

/** Compose: what is personal is marked. */
class ThanksActivity : ComponentActivity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        setContent {
            Column(Modifier.padding(24.dp, 80.dp)) {
                BasicText("Thank you", style = TextStyle(fontSize = 28.sp))
                BasicText("Order confirmed", style = TextStyle(fontSize = 18.sp))
                BasicText("Jane Doe, Main Street 1", Modifier.holmesMask(), TextStyle(fontSize = 18.sp))
                Choice("Stop recording", Holmes::stop)
                Choice("Record again", Holmes::resume)
            }
        }
    }
}

@Composable
private fun Choice(label: String, choose: () -> Unit) =
    BasicText(label, Modifier.clickable(onClick = choose).padding(vertical = 16.dp), TextStyle(fontSize = 18.sp))
