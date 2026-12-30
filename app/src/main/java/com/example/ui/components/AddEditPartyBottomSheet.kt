package com.example.ui.components

import android.app.Activity
import android.content.Intent
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.PartyEntity
import com.example.data.model.PartyType
import com.example.ui.strings.AppStrings
import com.example.ui.theme.HishabTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditPartyBottomSheet(
    existingParty: PartyEntity? = null,
    defaultType: PartyType = PartyType.CUSTOMER,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSaveNew: (name: String, phone: String, type: PartyType, openingBalance: Double, isReceivable: Boolean, note: String) -> Unit,
    onSaveEdit: (PartyEntity) -> Unit = {}
) {
    val colors = HishabTheme.colors
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditing = existingParty != null

    var name by remember { mutableStateOf(existingParty?.name ?: "") }
    var phone by remember { mutableStateOf(existingParty?.phone ?: "") }
    var partyType by remember { mutableStateOf(existingParty?.type ?: defaultType) }
    var openingBalanceText by remember { mutableStateOf("") }
    var openingIsReceivable by remember { mutableStateOf(partyType == PartyType.CUSTOMER) }
    var openingNote by remember { mutableStateOf("") }

    // Zero-permission Android Contacts picker — fills both name and phone in 1 tap!
    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val contactUri = result.data?.data ?: return@rememberLauncherForActivityResult
            runCatching {
                context.contentResolver.query(
                    contactUri,
                    arrayOf(
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        ContactsContract.CommonDataKinds.Phone.NUMBER
                    ),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                        val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                        val pickedName = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty().trim() else ""
                        val rawNumber = if (numIdx >= 0) cursor.getString(numIdx).orEmpty() else ""
                        val cleanedNumber = rawNumber.filter { it.isDigit() || it == '+' }
                        if (pickedName.isNotBlank()) name = pickedName
                        if (cleanedNumber.isNotBlank()) phone = cleanedNumber
                    }
                }
            }
        }
    }

    val openPhoneBook: () -> Unit = {
        val intent = Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
        runCatching { contactPickerLauncher.launch(intent) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.card,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp)
        ) {
            Text(
                text = if (isEditing) strings.editPartyTitle else strings.addPartyTitle,
                style = MaterialTheme.typography.titleLarge.copy(color = colors.inkPrimary)
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Party type segmented switch
            Text(
                text = strings.partyTypeLabel,
                style = MaterialTheme.typography.labelLarge.copy(color = colors.inkSecondary)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.canvas)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    onClick = {
                        partyType = PartyType.CUSTOMER
                        if (!isEditing) openingIsReceivable = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (partyType == PartyType.CUSTOMER) colors.teal else colors.canvas,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("party_type_customer")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = strings.customerLabel,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (partyType == PartyType.CUSTOMER) colors.onTeal else colors.inkSecondary
                            )
                        )
                    }
                }
                Surface(
                    onClick = {
                        partyType = PartyType.SUPPLIER
                        if (!isEditing) openingIsReceivable = false
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (partyType == PartyType.SUPPLIER) colors.teal else colors.canvas,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("party_type_supplier")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = strings.supplierLabel,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (partyType == PartyType.SUPPLIER) colors.onTeal else colors.inkSecondary
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 1-tap Phone Book picker button (zero READ_CONTACTS permission required!)
            Surface(
                onClick = openPhoneBook,
                shape = RoundedCornerShape(14.dp),
                color = colors.tealSoft.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, colors.teal.copy(alpha = 0.28f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pick_from_contacts_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Contacts,
                        contentDescription = null,
                        tint = colors.tealDeep,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (strings.isBangla) "ফোনবুক থেকে নাম ও নম্বর নিন" else "Pick Name & Number from Contacts",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = colors.tealDeep,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(strings.partyNameLabel) },
                placeholder = { Text(strings.partyNameHint) },
                leadingIcon = {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = colors.teal)
                },
                trailingIcon = {
                    IconButton(
                        onClick = openPhoneBook,
                        modifier = Modifier.testTag("party_name_contact_picker")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Contacts,
                            contentDescription = if (strings.isBangla) "ফোনবুক থেকে নিন" else "Pick from contacts",
                            tint = colors.teal
                        )
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.teal,
                    unfocusedBorderColor = colors.cardBorder,
                    focusedContainerColor = colors.canvas,
                    unfocusedContainerColor = colors.canvas
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("party_name_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text(strings.phoneLabel) },
                placeholder = { Text(strings.phoneHint) },
                leadingIcon = {
                    Icon(Icons.Rounded.Phone, contentDescription = null, tint = colors.teal)
                },
                trailingIcon = {
                    IconButton(
                        onClick = openPhoneBook,
                        modifier = Modifier.testTag("party_phone_contact_picker")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Contacts,
                            contentDescription = if (strings.isBangla) "ফোনবুক থেকে নম্বর নিন" else "Pick number from contacts",
                            tint = colors.teal
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.teal,
                    unfocusedBorderColor = colors.cardBorder,
                    focusedContainerColor = colors.canvas,
                    unfocusedContainerColor = colors.canvas
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("party_phone_input")
            )

            if (!isEditing) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = openingBalanceText,
                    onValueChange = { value ->
                        openingBalanceText = value.filter { it.isDigit() || it == '.' }
                    },
                    label = { Text(strings.openingBalanceLabel) },
                    placeholder = { Text(strings.openingBalanceHint) },
                    leadingIcon = {
                        Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = colors.teal)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.teal,
                        unfocusedBorderColor = colors.cardBorder,
                        focusedContainerColor = colors.canvas,
                        unfocusedContainerColor = colors.canvas
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("party_opening_balance_input")
                )

                if ((openingBalanceText.toDoubleOrNull() ?: 0.0) > 0.0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = { openingIsReceivable = true },
                            shape = RoundedCornerShape(12.dp),
                            color = if (openingIsReceivable) colors.creditTint else colors.canvas,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (openingIsReceivable) colors.credit else colors.cardBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (partyType == PartyType.SUPPLIER && strings.isBangla) {
                                        "অগ্রিম (পাবো)"
                                    } else {
                                        strings.receivableBadge
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (openingIsReceivable) colors.credit else colors.inkSecondary
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                        Surface(
                            onClick = { openingIsReceivable = false },
                            shape = RoundedCornerShape(12.dp),
                            color = if (!openingIsReceivable) colors.debitTint else colors.canvas,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (!openingIsReceivable) colors.debit else colors.cardBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (partyType == PartyType.SUPPLIER && strings.isBangla) {
                                        "বাকি আছে (দিবো)"
                                    } else {
                                        strings.payableBadge
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (!openingIsReceivable) colors.debit else colors.inkSecondary
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = openingNote,
                        onValueChange = { openingNote = it },
                        label = { Text(strings.openingNoteLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.teal,
                            unfocusedBorderColor = colors.cardBorder,
                            focusedContainerColor = colors.canvas,
                            unfocusedContainerColor = colors.canvas
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = {
                    if (isEditing && existingParty != null) {
                        onSaveEdit(
                            existingParty.copy(
                                name = name.trim(),
                                phone = phone.trim(),
                                type = partyType
                            )
                        )
                    } else {
                        onSaveNew(
                            name,
                            phone,
                            partyType,
                            openingBalanceText.toDoubleOrNull() ?: 0.0,
                            openingIsReceivable,
                            openingNote
                        )
                    }
                    onDismiss()
                },
                enabled = name.isNotBlank(),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.teal,
                    contentColor = colors.onTeal
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_party_button")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.saveButton,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = colors.onTeal,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}
