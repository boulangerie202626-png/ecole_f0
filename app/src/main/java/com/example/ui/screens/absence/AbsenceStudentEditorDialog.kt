package com.example.ui.screens.absence

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.absence.SchoolCycle
import com.example.absence.SchoolCycleConfig
import com.example.data.local.entity.StudentEntity
import com.example.ui.components.StudentAvatar
import com.example.ui.components.bidiInputTextStyle
import com.example.ui.components.ltrInputTextStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AbsenceStudentEditorSheet(
    existingStudent: StudentEntity?,
    availableClasses: List<String>,
    schoolCycle: SchoolCycle,
    languageCode: String,
    defaultClassName: String? = null,
    onDismiss: () -> Unit,
    onSave: (StudentEntity) -> Unit
) {
    val c = LocalAbsColors.current
    val lang = languageCode.uppercase()
    val isEditing = existingStudent != null
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var lastName by remember(existingStudent) { mutableStateOf(existingStudent?.resolvedLastName.orEmpty()) }
    var firstName by remember(existingStudent) { mutableStateOf(existingStudent?.resolvedFirstName.orEmpty()) }
    var className by remember(existingStudent, defaultClassName, availableClasses) {
        mutableStateOf(
            existingStudent?.className?.takeIf { it.isNotBlank() }
                ?: defaultClassName?.takeIf { it.isNotBlank() }
                ?: availableClasses.firstOrNull().orEmpty()
        )
    }
    var gender by remember(existingStudent) {
        mutableStateOf(if (existingStudent?.gender.equals("M", ignoreCase = true)) "M" else "F")
    }
    var referenceId by remember(existingStudent) { mutableStateOf(existingStudent?.referenceId.orEmpty()) }
    var parentPhone by remember(existingStudent) { mutableStateOf(existingStudent?.parentPhone.orEmpty()) }
    var parentName by remember(existingStudent) { mutableStateOf(existingStudent?.parentName.orEmpty()) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var classError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AbsColors.PurplePrimary,
        unfocusedBorderColor = c.border,
        errorBorderColor = AbsColors.RedSolid,
        focusedTextColor = c.textPrimary,
        unfocusedTextColor = c.textPrimary,
        cursorColor = AbsColors.PurplePrimary,
        focusedLabelColor = c.purpleText,
        unfocusedLabelColor = c.textSecondary,
        focusedContainerColor = c.cardElevated,
        unfocusedContainerColor = c.cardElevated,
        errorContainerColor = c.cardElevated
    )

    val detectedLevel = remember(className, schoolCycle) {
        val trimmed = className.trim()
        if (trimmed.isBlank()) "" else SchoolCycleConfig.extractLevelCode(trimmed, schoolCycle)
    }
    val detectedLevelLabel = remember(detectedLevel, lang) {
        if (detectedLevel.isBlank()) "" else {
            SchoolCycleConfig.specForCode(detectedLevel)?.label(lang) ?: detectedLevel
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.card
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (existingStudent != null) {
                        StudentAvatar(
                            student = existingStudent,
                            size = 44.dp,
                            borderColor = c.purpleSoft,
                            borderWidth = 1.5.dp
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(c.purpleTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = c.purpleText,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (lang) {
                                "AR" -> if (isEditing) "تعديل بيانات التلميذ" else "إضافة تلميذ جديد"
                                "EN" -> if (isEditing) "Edit student" else "Add student"
                                else -> if (isEditing) "Modifier l'élève" else "Ajouter un élève"
                            },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = c.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when (lang) {
                                "AR" -> "المعلومات متزامنة مع فضاء المطعم"
                                "EN" -> "Synced with the canteen space"
                                else -> "Synchronisé avec l'espace cantine"
                            },
                            fontSize = 12.sp,
                            color = c.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("abs_student_editor_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = when (lang) {
                            "AR" -> "إغلاق"
                            "EN" -> "Close"
                            else -> "Fermer"
                        },
                        tint = c.textSecondary
                    )
                }
            }

            // Last name & First name
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = lastName,
                    onValueChange = {
                        lastName = it
                        if (nameError != null) nameError = null
                    },
                    label = {
                        Text(
                            when (lang) {
                                "AR" -> "اللقب *"
                                "EN" -> "Last name *"
                                else -> "Nom *"
                            }
                        )
                    },
                    singleLine = true,
                    isError = nameError != null,
                    textStyle = bidiInputTextStyle(
                        text = lastName,
                        baseStyle = TextStyle(fontSize = 14.sp, color = c.textPrimary)
                    ),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("abs_student_lastname_input")
                )
                OutlinedTextField(
                    value = firstName,
                    onValueChange = {
                        firstName = it
                        if (nameError != null) nameError = null
                    },
                    label = {
                        Text(
                            when (lang) {
                                "AR" -> "الاسم *"
                                "EN" -> "First name *"
                                else -> "Prénom *"
                            }
                        )
                    },
                    singleLine = true,
                    isError = nameError != null,
                    textStyle = bidiInputTextStyle(
                        text = firstName,
                        baseStyle = TextStyle(fontSize = 14.sp, color = c.textPrimary)
                    ),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("abs_student_firstname_input")
                )
            }
            if (nameError != null) {
                Text(
                    text = nameError.orEmpty(),
                    color = AbsColors.RedSolid,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            // Gender toggle
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = when (lang) {
                        "AR" -> "الجنس"
                        "EN" -> "Gender"
                        else -> "Sexe"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = c.textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GenderChoiceChip(
                        label = when (lang) {
                            "AR" -> "بنت (أنثى)"
                            "EN" -> "Girl (F)"
                            else -> "Fille (F)"
                        },
                        selected = gender == "F",
                        onClick = { gender = "F" },
                        testTag = "abs_student_gender_f",
                        modifier = Modifier.weight(1f)
                    )
                    GenderChoiceChip(
                        label = when (lang) {
                            "AR" -> "ولد (ذكر)"
                            "EN" -> "Boy (M)"
                            else -> "Garçon (M)"
                        },
                        selected = gender == "M",
                        onClick = { gender = "M" },
                        testTag = "abs_student_gender_m",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Class selector (editable input + quick-pick chips)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = className,
                    onValueChange = {
                        className = it
                        if (classError != null) classError = null
                    },
                    label = {
                        Text(
                            when (lang) {
                                "AR" -> "القسم / الفوج *"
                                "EN" -> "Class *"
                                else -> "Classe *"
                            }
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = null,
                            tint = c.purpleText,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    supportingText = when {
                        classError != null -> {
                            { Text(classError.orEmpty(), color = AbsColors.RedSolid, fontSize = 12.sp) }
                        }
                        detectedLevelLabel.isNotBlank() -> {
                            {
                                Text(
                                    text = when (lang) {
                                        "AR" -> "المستوى: $detectedLevelLabel"
                                        "EN" -> "Level: $detectedLevelLabel"
                                        else -> "Niveau : $detectedLevelLabel"
                                    },
                                    color = c.purpleText,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        else -> null
                    },
                    singleLine = true,
                    isError = classError != null,
                    textStyle = bidiInputTextStyle(
                        text = className,
                        baseStyle = TextStyle(fontSize = 14.sp, color = c.textPrimary)
                    ),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Next
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("abs_student_class_input")
                )

                if (availableClasses.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableClasses.forEach { cls ->
                            val isSelected = className.trim().equals(cls, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) c.purpleSoft else c.cardElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) AbsColors.PurplePrimary else c.border
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable(role = Role.Button) {
                                        className = cls
                                        classError = null
                                    }
                                    .testTag("abs_student_class_chip_$cls")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = c.purpleText,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = cls,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) c.purpleText else c.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Reference ID (optional)
            OutlinedTextField(
                value = referenceId,
                onValueChange = { referenceId = it },
                label = {
                    Text(
                        when (lang) {
                            "AR" -> "رقم التعريف (اختياري)"
                            "EN" -> "Student ID / Badge (optional)"
                            else -> "Identifiant / Badge (optionnel)"
                        }
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = c.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                },
                singleLine = true,
                textStyle = ltrInputTextStyle(
                    baseStyle = TextStyle(fontSize = 14.sp, color = c.textPrimary)
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Ascii,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("abs_student_id_input")
            )

            // Parent Phone (optional, validated if non-blank)
            OutlinedTextField(
                value = parentPhone,
                onValueChange = {
                    parentPhone = it
                    if (phoneError != null) phoneError = null
                },
                label = {
                    Text(
                        when (lang) {
                            "AR" -> "رقم هاتف الولي (اختياري)"
                            "EN" -> "Guardian phone (optional)"
                            else -> "Téléphone du parent (optionnel)"
                        }
                    )
                },
                placeholder = { Text("05XX XX XX XX", color = c.textSecondary.copy(alpha = 0.6f)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Phone,
                        contentDescription = null,
                        tint = if (phoneError != null) AbsColors.RedSolid else c.purpleText,
                        modifier = Modifier.size(20.dp)
                    )
                },
                supportingText = if (phoneError != null) {
                    { Text(phoneError.orEmpty(), color = AbsColors.RedSolid, fontSize = 12.sp) }
                } else null,
                isError = phoneError != null,
                singleLine = true,
                textStyle = ltrInputTextStyle(
                    baseStyle = TextStyle(fontSize = 14.sp, color = c.textPrimary)
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("abs_student_phone_input")
            )

            // Parent Name (optional)
            OutlinedTextField(
                value = parentName,
                onValueChange = { parentName = it },
                label = {
                    Text(
                        when (lang) {
                            "AR" -> "اسم الولي (اختياري)"
                            "EN" -> "Guardian name (optional)"
                            else -> "Nom du parent (optionnel)"
                        }
                    )
                },
                singleLine = true,
                textStyle = bidiInputTextStyle(
                    text = parentName,
                    baseStyle = TextStyle(fontSize = 14.sp, color = c.textPrimary)
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                ),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("abs_student_parent_name_input")
            )

            Spacer(Modifier.height(4.dp))

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, c.border),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("abs_student_editor_cancel_btn")
                ) {
                    Text(
                        text = when (lang) {
                            "AR" -> "إلغاء"
                            "EN" -> "Cancel"
                            else -> "Annuler"
                        },
                        color = c.textSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = {
                        val trimmedFirst = firstName.trim()
                        val trimmedLast = lastName.trim()
                        val trimmedClass = className.trim()
                        val trimmedPhone = parentPhone.trim()

                        var valid = true
                        if (trimmedFirst.isEmpty() && trimmedLast.isEmpty()) {
                            nameError = when (lang) {
                                "AR" -> "يرجى إدخال اسم أو لقب التلميذ."
                                "EN" -> "Please enter the student's name."
                                else -> "Veuillez saisir le nom ou le prénom de l'élève."
                            }
                            valid = false
                        }
                        if (trimmedClass.isEmpty()) {
                            classError = when (lang) {
                                "AR" -> "يرجى اختيار أو كتابة القسم."
                                "EN" -> "Please select or enter a class."
                                else -> "Veuillez choisir ou saisir une classe."
                            }
                            valid = false
                        }
                        if (trimmedPhone.isNotEmpty() && !StudentEntity.isValidParentPhone(trimmedPhone)) {
                            phoneError = when (lang) {
                                "AR" -> "رقم الهاتف غير صالح (مثال: 0550123456)."
                                "EN" -> "Invalid phone number (e.g. 0550123456)."
                                else -> "Numéro invalide (ex: 0550123456)."
                            }
                            valid = false
                        }
                        if (!valid) return@Button

                        val normalizedPhone = if (trimmedPhone.isEmpty()) "" else StudentEntity.normalizePhoneNumber(trimmedPhone)
                        val result = (existingStudent ?: StudentEntity(
                            className = trimmedClass,
                            badgeCode = referenceId.trim()
                        )).copy(
                            studentUid = referenceId.trim(),
                            firstName = trimmedFirst,
                            lastName = trimmedLast,
                            fullName = StudentEntity.composeFullName(trimmedFirst, trimmedLast),
                            className = trimmedClass,
                            gender = gender,
                            badgeCode = referenceId.trim().ifBlank { existingStudent?.badgeCode.orEmpty() },
                            parentPhone = normalizedPhone,
                            parentName = parentName.trim()
                        )
                        onSave(result)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AbsColors.PurplePrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 50.dp)
                        .testTag("abs_student_editor_save_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = when (lang) {
                            "AR" -> if (isEditing) "حفظ التغييرات" else "إضافة التلميذ"
                            "EN" -> if (isEditing) "Save changes" else "Add student"
                            else -> if (isEditing) "Enregistrer" else "Ajouter l'élève"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun GenderChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val c = LocalAbsColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) c.purpleSoft else c.cardElevated,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) AbsColors.PurplePrimary else c.border
        ),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = c.purpleText,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) c.purpleText else c.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
