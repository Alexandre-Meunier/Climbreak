package com.example.climbreak.ui.carte

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.climbreak.data.local.Salle
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.expressions.dsl.Feature as FeatureExpression
import org.maplibre.compose.expressions.dsl.condition
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.switch
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.layers.LocationIndicatorLayer
import org.maplibre.compose.location.LocationState
import org.maplibre.compose.location.LocationTrackingEffect
import org.maplibre.compose.location.updateCamera
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.FeatureCollection
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.geojson.Position

private val VertClimbreak = Color(0xFF1A6B4A)
private val BleuSelection = Color(0xFF1976D2)

@Composable
fun SallesMap(
    salles: List<Salle>,
    selectionId: String?,
    onSalleClick: (salleId: String) -> Unit,
    locationState: LocationState?,
    modifier: Modifier = Modifier,
) {
    val flavor = if (isSystemInDarkTheme()) "dark" else "bright"

    val donnees = remember(salles, selectionId) { GeoJsonData.Features(sallesEnGeoJson(salles, selectionId)) }

    val mapState = rememberMapState(
        baseStyle = BaseStyle.Uri("https://tiles.openfreemap.org/styles/$flavor"),
        initialCameraPosition = CameraPosition(
            center = Position(longitude = 2.3522, latitude = 48.8566),
            zoom = 12.0
        ),
    ) {
        val source = rememberGeoJsonSource(data = donnees)

        CircleLayer(
            id = "salles",
            source = source,
            color = switch(
                condition(FeatureExpression.has("selected"), const(BleuSelection)),
                fallback = const(VertClimbreak),
            ),
            radius = const(9.dp),
            strokeColor = const(Color.White),
            strokeWidth = const(2.dp),
            hitPadding = 8.dp,
            onClick = { features ->
                val id = features.firstOrNull()?.properties?.get("id")?.jsonPrimitive?.content
                if (id != null) onSalleClick(id)
                ClickResult.Consume
            },
        )

        if (locationState != null) {
            LocationIndicatorLayer(id = "user", locationState = locationState)
        }
    }

    if (locationState != null) {
        LocationTrackingEffect(locationState = locationState) {
            if (previousLocation == null) {
                mapState.animateCamera(CameraUpdate(center = currentLocation.position, zoom = 15.0))
            } else {
                updateCamera(mapState)
            }
        }
    }

    MaplibreMap(modifier = modifier, state = mapState)
}

private fun sallesEnGeoJson(salles: List<Salle>, selectionId: String?) = FeatureCollection(
    salles.map { salle ->
        Feature(
            geometry = Point(Position(longitude = salle.longitude, latitude = salle.latitude)),
            properties = buildJsonObject {
                put("id", salle.id)
                put("name", salle.name)
                if (salle.id == selectionId) put("selected", true)
            }
        )
    }
)