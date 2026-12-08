package com.example.ucp2.uicontroller.route

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail_hewan"
    const val itemIdArg = "idHewan"
    val routeWithArgs = "$route/{$itemIdArg}"
}