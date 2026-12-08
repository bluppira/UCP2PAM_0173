package com.example.ucp2.uicontroller.route

object DestinasiEdit : DestinasiNavigasi {
    override val route = "item_edit"
    const val itemIdArg = "idHewan"
    val routeWithArgs = "$route/{$itemIdArg}"
}