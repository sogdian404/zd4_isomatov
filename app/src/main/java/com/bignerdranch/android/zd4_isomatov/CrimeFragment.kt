package com.bignerdranch.android.zd4_isomatov

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import java.util.Calendar

private const val REQUEST_DATE = 0
private var suspectPhoneNumber: String? = null

class CrimeFragment(var crime: Crime) : Fragment() {

    private lateinit var titleField :EditText
    private lateinit var dateButton : Button
    private lateinit var solvedCheckBox : CheckBox
    private lateinit var suspectButton : Button
    private lateinit var sendCrimeButton : Button
    private lateinit var callButton: Button
    private lateinit var buttonSave: Button
    private lateinit var buttonList: Button


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_crime, container, false)

        titleField = view.findViewById(R.id.titleEdit) as EditText
        titleField.setText(crime.title)
        dateButton = view.findViewById(R.id.buttonDate) as Button
        solvedCheckBox = view.findViewById(R.id.crime_solved) as CheckBox
        sendCrimeButton = view.findViewById(R.id.buttonSendReport)
        suspectButton = view.findViewById(R.id.buttonChoose)
        callButton = view.findViewById(R.id.buttonCall)
        buttonSave = view.findViewById(R.id.buttonSave)
        buttonList = view.findViewById(R.id.buttonList)

        buttonSave.setOnClickListener {
            val db = MainDB.getDb(this.requireContext())
            Thread{
                if (!db.getDao().itemExists(crime.title))
                {
                    db.getDao().insertItem(crime)
                }
            }.start()
        }

        buttonList.setOnClickListener {
            val listFragment = CrimeListFragment()
            parentFragmentManager
                .beginTransaction()
                .replace(R.id.fragment_container, listFragment)
                .addToBackStack("")
                .commit()
        }

        solvedCheckBox.isEnabled = false
        dateButton.apply {
            text = Calendar.getInstance().time.toString()
            isEnabled = false
        }

        suspectButton.apply {
            val pickContactIntent = Intent(
                Intent.ACTION_PICK,
                ContactsContract.Contacts.CONTENT_URI
            )

            updateSuspectButtonText()

            setOnClickListener {
                startActivityForResult(pickContactIntent, REQUEST_CONTACT)
            }
        }

        callButton.apply {
            updateCallButtonVisibility()

            setOnClickListener {
                if (crime.suspect.isBlank()) {
                    Snackbar.make(this, "Сначала выберите подозреваемого", Snackbar.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                if (suspectPhoneNumber.isNullOrBlank()) {
                    Snackbar.make( this,"У подозреваемого нет номера телефона", Snackbar.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                makePhoneCall()
            }
        }

        sendCrimeButton.setOnClickListener {
            val intent = Intent().apply {
                action = Intent.ACTION_SEND
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, getCrimeReport())
            }

            val packageManager = requireActivity().packageManager
            if (intent.resolveActivity(packageManager) != null) {
                startActivity(intent)
            } else {
                Snackbar.make(
                    this.suspectButton,
                    "Нет приложений для отправки сообщения",
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        }

        return view
    }
    override fun onStart() {
        super.onStart()
        val titleWatcher = object : TextWatcher
        {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                crime.title = s.toString()
                if (s.toString() != "")
                {
                    solvedCheckBox.isEnabled = true
                }
                else
                {
                    solvedCheckBox.isEnabled = false
                    dateButton.isEnabled = false
                    solvedCheckBox.isChecked = false
                }
            }

            override fun afterTextChanged(s: Editable?) {

            }
        }
        titleField.addTextChangedListener(titleWatcher)
        fun Check(view: View)
        {
            Snackbar.make(
                view,
                "Нажат Checkbox",
                Snackbar.LENGTH_SHORT
            ).show()
            crime.solved = solvedCheckBox.isChecked
            dateButton.isEnabled = solvedCheckBox.isChecked
        }
        solvedCheckBox.apply {
            setOnCheckedChangeListener { _, isChecked -> Check(view as View)  }
        }
    }

private fun getContactPhoneNumber(contactId: String): String? {
    return try {
        val phoneCursor = requireActivity().contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            null,
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = ?",
            arrayOf(contactId),
            null
        )

        phoneCursor?.use { cursor ->
            if (cursor.moveToFirst()) {
                val phoneNumberIndex = cursor.getColumnIndex(
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                )
                cursor.getString(phoneNumberIndex)
            } else {
                null
            }
        }
    } catch (e: SecurityException) {
        null
    }
}

    private fun handleSelectedContact(contactUri: Uri?) {
    contactUri?.let { uri ->
        val queryFields = arrayOf(
            ContactsContract.Contacts.DISPLAY_NAME,
            ContactsContract.Contacts._ID
        )

        try {
            requireActivity().contentResolver.query(
                uri,
                queryFields,
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val suspectName = cursor.getString(0)
                    val contactId = cursor.getString(1)

                    crime.suspect = suspectName

                    suspectPhoneNumber = getContactPhoneNumber(contactId)

                    updateSuspectButtonText()
                    updateCallButtonVisibility()

                    val message = if (suspectPhoneNumber != null) {
                        "Подозреваемый выбран: $suspectName (телефон доступен)"
                    } else {
                        "Подозреваемый выбран: $suspectName (телефон отсутствует)"
                    }
                    Snackbar.make(this.suspectButton, message, Snackbar.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            Snackbar.make(this.suspectButton, "Ошибка доступа к контактам", Snackbar.LENGTH_SHORT).show()
        }
    }
}

private fun makePhoneCall() {
    suspectPhoneNumber?.let { phoneNumber ->
        val phoneUri = Uri.parse("tel:${phoneNumber.trim()}")

        val dialIntent = Intent(Intent.ACTION_DIAL, phoneUri)

        if (dialIntent.resolveActivity(requireActivity().packageManager) != null) {
            startActivity(dialIntent)
        } else {
            Snackbar.make(this.suspectButton, "Нет приложения для звонков", Snackbar.LENGTH_SHORT).show()
        }
    }
}
private fun updateCallButtonVisibility() {
    callButton.isEnabled = crime.suspect.isNotBlank() &&
            suspectPhoneNumber != null
}


private fun updateSuspectButtonText() {
        val buttonText = if (crime.suspect.isNotBlank()) {
            crime.suspect
        } else {
            getString(R.string.case_suspect)
        }
        suspectButton.text = buttonText
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        when (requestCode) {
            REQUEST_CONTACT -> {
                if (resultCode == Activity.RESULT_OK && data != null) {
                    handleSelectedContact(data.data)
                }
            }
            REQUEST_SEND_REPORT -> {
                if (resultCode == Activity.RESULT_OK) {
                    Snackbar.make(
                        this.suspectButton,
                        "Отчет отправлен",
                        Snackbar.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
    private fun hasContacts(): Boolean {
        return try {
            val cursor = requireActivity().contentResolver.query(
                ContactsContract.Contacts.CONTENT_URI,
                null,
                null,
                null,
                null
            )

            val hasContacts = cursor?.use {
                it.count > 0
            } ?: false

            cursor?.close()
            hasContacts
        } catch (e: Exception) {
            Snackbar.make(this.suspectButton, "Нет разрешения на чтение контактов", Snackbar.LENGTH_SHORT).show()
            false
        }
    }

    private fun getCrimeReport(): String {
        val solvedString = if (crime.solved) {
            getString(R.string.case_solved)
        } else {
            getString(R.string.case_not_solved)
        }

        val dateString = crime.date

        val suspect = if (crime.suspect.isBlank()) {
            getString(R.string.case_no_suspect)
        } else {
            getString(R.string.case_suspect, crime.suspect)
        }

        return getString(
            R.string.crime_discovered,
            crime.title,
            dateString,
            solvedString,
            suspect
        )
    }



    companion object {
        private const val REQUEST_CONTACT = 1
        private const val REQUEST_SEND_REPORT = 2
    }
}