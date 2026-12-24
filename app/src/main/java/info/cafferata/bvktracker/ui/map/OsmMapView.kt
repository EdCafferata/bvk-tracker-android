package info.cafferata.bvktracker.ui.map

import android.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import info.cafferata.bvktracker.gpx.GpxPoint
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.TilesOverlay

private val HAVEN_BVK = GeoPoint(52.4170, 5.2175)

@Composable
fun OsmMapView(
    baseLayer: TileServer,
    showSeaMarks: Boolean,
    trackPoints: List<GpxPoint>,
    currentLocation: GpxPoint?,
    followUser: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val mapView = remember { MapView(context) }
    val trackLine = remember { Polyline().apply { outlinePaint.color = Color.RED; outlinePaint.strokeWidth = 6f } }
    val positionMarker = remember { Marker(mapView) }
    var seaMarksOverlay by remember { androidx.compose.runtime.mutableStateOf<TilesOverlay?>(null) }

    DisposableEffect(Unit) {
        mapView.setMultiTouchControls(true)
        // osmdroid's ingebouwde zoom-knoppen (CustomZoomButtonsController) uitzetten:
        // die lieten de app crashen bij +/- in deze Compose-opzet. We bieden hieronder
        // eigen +/- knoppen aan die veilig controller.zoomIn()/zoomOut() aanroepen.
        mapView.zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
        // Begrens hoe ver je mag inzoomen (~40m-schaal, gelijk aan iOS). Zo kom je niet
        // voorbij het punt waar nog bruikbaar kaartbeeld is.
        mapView.setMaxZoomLevel(18.0)
        mapView.controller.setZoom(13.0)
        mapView.controller.setCenter(HAVEN_BVK)
        mapView.overlays.add(trackLine)
        positionMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
        mapView.overlays.add(positionMarker)
        onDispose { mapView.onDetach() }
    }

    LaunchedEffect(baseLayer) {
        mapView.setTileSource(baseLayer.toTileSource())
        mapView.invalidate()
    }

    LaunchedEffect(showSeaMarks) {
        seaMarksOverlay?.let { mapView.overlayManager.remove(it) }
        seaMarksOverlay = null
        if (showSeaMarks) {
            val provider = org.osmdroid.tileprovider.MapTileProviderBasic(context)
            provider.tileSource = TileServer.OPEN_SEA_MAP.toTileSource()
            val overlay = TilesOverlay(provider, context)
            overlay.loadingBackgroundColor = Color.TRANSPARENT
            mapView.overlayManager.add(overlay)
            seaMarksOverlay = overlay
        }
        mapView.invalidate()
    }

    LaunchedEffect(trackPoints.size) {
        trackLine.setPoints(trackPoints.map { GeoPoint(it.latitude, it.longitude) })
        mapView.invalidate()
    }

    LaunchedEffect(currentLocation, followUser) {
        val loc = currentLocation ?: return@LaunchedEffect
        val geoPoint = GeoPoint(loc.latitude, loc.longitude)
        positionMarker.position = geoPoint
        if (followUser) mapView.controller.animateTo(geoPoint)
        mapView.invalidate()
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())

        // Bronvermelding (verplicht voor OpenStreetMap e.a.): onder de bovenste knoppenrij,
        // want onderin liggen de weer-/afstandkaarten eroverheen.
        val uriHandler = LocalUriHandler.current
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 64.dp, end = 12.dp),
            horizontalAlignment = Alignment.End,
        ) {
            listOfNotNull(baseLayer, TileServer.OPEN_SEA_MAP.takeIf { showSeaMarks }).forEach { server ->
                Text(
                    server.attribution,
                    color = androidx.compose.ui.graphics.Color.Black,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    modifier = Modifier
                        .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.75f))
                        .clickable { runCatching { uriHandler.openUri(server.attributionUrl) } }
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }

        // Eigen zoom +/- knoppen (vervangt osmdroid's crashende ingebouwde knoppen)
        // Rechts in het midden: onderin liggen de weer-/afstandkaarten en de startknop eroverheen.
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SmallFloatingActionButton(onClick = { mapView.controller.zoomIn() }) {
                Icon(Icons.Filled.Add, contentDescription = "Inzoomen")
            }
            SmallFloatingActionButton(onClick = { mapView.controller.zoomOut() }) {
                Icon(Icons.Filled.Remove, contentDescription = "Uitzoomen")
            }
        }
    }
}
