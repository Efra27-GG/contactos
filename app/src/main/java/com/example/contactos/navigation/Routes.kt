package com.example.contactos.navigation

object Routes {
    const val CONTACT_LIST = "contact_list"
    const val CONTACT_DETAIL = "contact_detail"
    const val CONTACT_FORM = "contact_form"

    const val CONTACT_ID_ARG = "contactId"

    const val CONTACT_DETAIL_ROUTE = "$CONTACT_DETAIL/{$CONTACT_ID_ARG}"
    const val CONTACT_FORM_EDIT_ROUTE = "$CONTACT_FORM/{$CONTACT_ID_ARG}"
}