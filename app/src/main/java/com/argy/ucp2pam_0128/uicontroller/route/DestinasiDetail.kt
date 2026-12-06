package com.argy.ucp2pam_0128.uicontroller.route

import com.argy.ucp2pam_0128.R

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail_hewan"
    override val titleRes = R.string.detail_hewan
    const val itemIdArg = "idHewan"
    val routeWithArgs = "$route/{$itemIdArg}"
}
