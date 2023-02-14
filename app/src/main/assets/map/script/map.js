var map;
function initMap() {

    map = new OpenLayers.Map('map', {
        projection: new OpenLayers.Projection("EPSG:900913"),
        units: "m",
        controls: [new OpenLayers.Control.PinchZoom({
            pinchStart: function (evt, pinchData) {
                canZoom = true;
            }

        })]
    });
    var wmsLayer = new OpenLayers.Layer.WMS("جاده های ایران",
        "http://webgis.behinlabs.com/behinmap/wms", { layers: 'behinspatial:iran_roads' });
    var gmap = new OpenLayers.Layer.Google("گوگل استریت");
    var gsat = new OpenLayers.Layer.Google(
        "تصویر ماهواره ای گوگل",
        { type: google.maps.MapTypeId.SATELLITE, numZoomLevels: 22 }
    );
    var osm = new OpenLayers.Layer.OSM("نقشه OSM");
    map.addLayers([gmap, gsat, osm, wmsLayer]);
    map.addControl(new OpenLayers.Control.LayerSwitcher());
    map.addControl(new OpenLayers.Control.TouchNavigation({
        dragPanOptions: {
            enableKinetic: true
        }, defaultClick: function () {

            canZoom = true;

        }
    }));
    map.setCenter(new OpenLayers.LonLat(5751867.26840, 3846225.27112), 13);


    add_drawing();
    add_measurment();
    mapclick_event();
    add_routingLayer();
    //App.ShowAllCamp();
}
var camp_markers;
function addCampLocation(lon, lat, blnRemoveMarker, content) {

    var lonlat = new OpenLayers.LonLat(lon, lat).transform(new OpenLayers.Projection("EPSG:4326"), map.getProjection())

    if (typeof blnRemoveMarker == 'undefined') {
        blnRemoveMarker = true;
    }
    if (blnRemoveMarker) {
        if (camp_markers != null)
            camp_markers.destroy();
        camp_markers = null;
    }

    if (camp_markers == null) {
        camp_markers = new OpenLayers.Layer.Markers("کمپ های نوروزی");
        map.addLayer(camp_markers);
    }

    var _width = 30;
    var _height = 38;
    var size = new OpenLayers.Size(_width, _height);

    var _offset = new OpenLayers.Pixel(-(size.w / 2), -size.h);

    var iconName = "camp";


    var icon = new OpenLayers.Icon('img/' + iconName + '.png', size, _offset);
    var marker = new OpenLayers.Marker(lonlat, icon);

    camp_markers.addMarker(marker);
    map.setLayerIndex(camp_markers, map.layers.length - 1);
    map.zoomToExtent(camp_markers.getDataExtent());
    if (typeof content != 'undefined' && content != null) {
        $('#' + icon.imageDiv.id).tooltipster({
            content: content,
            position: 'top',
            animation: 'grow',
            delay: 200,
            theme: '.tooltipster-punk',
            touchDevices: true,
            trigger: 'click',
            contentAsHTML:true
        });
    }
    //return icon.imageDiv.id;
}
var drawControls, pointLayer, lineLayer, polygonLayer;
function add_drawing() {
    pointLayer = new OpenLayers.Layer.Vector("نقطه");
    lineLayer = new OpenLayers.Layer.Vector("خط");
    polygonLayer = new OpenLayers.Layer.Vector("چندضلعی");
    map.addLayers([pointLayer, lineLayer, polygonLayer]);
    drawControls = {
        point: new OpenLayers.Control.DrawFeature(pointLayer,
            OpenLayers.Handler.Point),
        line: new OpenLayers.Control.DrawFeature(lineLayer,
            OpenLayers.Handler.Path),
        polygon: new OpenLayers.Control.DrawFeature(polygonLayer,
            OpenLayers.Handler.Polygon)
    };

    for (var key in drawControls) {
        map.addControl(drawControls[key]);
    }

}
function toggleControl(element) {
    for (key in drawControls) {
        var control = drawControls[key];
        if (element == key) {
            control.activate();
        } else {
            control.deactivate();
        }
    }
}
function delete_drawing() {
    pointLayer.removeAllFeatures();
    lineLayer.removeAllFeatures();
    polygonLayer.removeAllFeatures();
}

var measureControls;
function add_measurment() {
    // style the sketch fancy
    var sketchSymbolizers = {
        "Point": {
            pointRadius: 4,
            graphicName: "square",
            fillColor: "white",
            fillOpacity: 1,
            strokeWidth: 1,
            strokeOpacity: 1,
            strokeColor: "#333333"
        },
        "Line": {
            strokeWidth: 3,
            strokeOpacity: 1,
            strokeColor: "#666666",
            strokeDashstyle: "dash"
        },
        "Polygon": {
            strokeWidth: 2,
            strokeOpacity: 1,
            strokeColor: "#666666",
            fillColor: "white",
            fillOpacity: 0.3
        }
    };
    var style = new OpenLayers.Style();
    style.addRules([
        new OpenLayers.Rule({ symbolizer: sketchSymbolizers })
    ]);
    var styleMap = new OpenLayers.StyleMap({ "default": style });

    // allow testing of specific renderers via "?renderer=Canvas", etc
    var renderer = OpenLayers.Util.getParameters(window.location.href).renderer;
    renderer = (renderer) ? [renderer] : OpenLayers.Layer.Vector.prototype.renderers;

    measureControls = {
        line: new OpenLayers.Control.Measure(
            OpenLayers.Handler.Path, {
                persist: true,
                handlerOptions: {
                    layerOptions: {
                        renderers: renderer,
                        styleMap: styleMap
                    }
                }
            }
        ),
        polygon: new OpenLayers.Control.Measure(
            OpenLayers.Handler.Polygon, {
                persist: true,
                handlerOptions: {
                    layerOptions: {
                        renderers: renderer,
                        styleMap: styleMap
                    }
                }
            }
        )
    };

    var control;
    for (var key in measureControls) {
        control = measureControls[key];
        control.events.on({
            "measure": handleMeasurements,
            "measurepartial": handleMeasurements
        });
        map.addControl(control);
    }
}
function toggleMeasureControl(element) {
    $('#output').html('').hide();
    for (key in measureControls) {
        var control = measureControls[key];
        if (element == key) {
            $('#output').html('').show();
            control.activate();
        } else {

            control.deactivate();
        }
    }
}
function handleMeasurements(event) {
    var geometry = event.geometry;
    var units = event.units;
    var order = event.order;
    var measure = event.measure;
   
    var out = "";
    if (order == 1) {
        out += units + "فاصله: " + measure.toFixed(3);
    } else {
        out += units + "<sup>2</" + "sup>" + "مساحت: " + measure.toFixed(3);
    }
    $('#output').html(out);
}

//0- addcamp
//1- direction
//2- search polygon
//3- none
var current_control = 3;

var routing_points = 0;
var path1, path2;
function mapclick_event() {
    OpenLayers.Control.Click = OpenLayers.Class(OpenLayers.Control, {
        defaultHandlerOptions: {
            'single': true,
            'double': false,
            'pixelTolerance': 0,
            'stopSingle': false,
            'stopDouble': false
        },

        initialize: function (options) {
            this.handlerOptions = OpenLayers.Util.extend(
                {}, this.defaultHandlerOptions
            );
            OpenLayers.Control.prototype.initialize.apply(
                this, arguments
            );
            this.handler = new OpenLayers.Handler.Click(
                this, {
                    'click': this.trigger
                }, this.handlerOptions
            );
        },

        trigger: function (event) {
            var lonlat = map.getLonLatFromPixel(event.xy);
            switch (current_control) {
                case 0:
                    

                    addMarker(lonlat.lon, lonlat.lat, true, "camp");
                    var tmplonlat = lonlat.transform(map.getProjection(), new OpenLayers.Projection("EPSG:4326"));
                    App.SelectCampLoc(tmplonlat.lon, tmplonlat.lat);
                    break;
                case 1:
                    if (routing_points == 0) {


                        routingLayer.removeAllFeatures();
                        addMarker(lonlat.lon, lonlat.lat, true, "start_marker");
                        path1 = lonlat.transform(map.getProjection(), new OpenLayers.Projection("EPSG:4326"));

                        routing_points++;
                    } else {
                        addMarker(lonlat.lon, lonlat.lat, false, "end_marker");
                        path2 = lonlat.transform(map.getProjection(), new OpenLayers.Projection("EPSG:4326"));

                        var directionsService = new google.maps.DirectionsService;
                        var directionsDisplay = new google.maps.DirectionsRenderer;

                        displayRoute({ lat: path1.lat, lng: path1.lon }, { lat: path2.lat, lng: path2.lon }, directionsService, directionsDisplay);
                        routing_points = 0;
                        current_control = 1;
                    }
                    break;
            }
            
        }
        });
    var click = new OpenLayers.Control.Click();
    map.addControl(click);
    click.activate();

}
// اضافه کردن امکان مسیریابی یا لایه مسیریابی
var routingLayer;
function add_routingLayer() {
    //console.log('');
    var RoutingLayerStylePrimary = new OpenLayers.StyleMap({
        'default': { 'pointRadius': 0, strokeWidth: 5, strokeColor: "#0066FF", strokeOpacity: 1, fillOpacity: 1, fillColor: "#3399FF" },
        'select': { 'pointRadius': 0, strokeWidth: 5, strokeColor: "#0066FF", strokeOpacity: 1, fillOpacity: 1, fillColor: "#3399FF" },
        'temporary': { 'pointRadius': 0, strokeWidth: 5, strokeColor: "#0066FF", strokeOpacity: 1, fillOpacity: 1, fillColor: "#3399FF" }
    });

    routingLayer = new OpenLayers.Layer.Vector("مسیریابی", { styleMap: RoutingLayerStylePrimary });
    map.addLayer(routingLayer);


}
function displayRoute(origin, destination, service, display) {
    service.route({
        origin: origin,  // .
        destination: destination,  // .
        travelMode: 'DRIVING',
        avoidTolls: true
    }, function (response, status) {
        debugger;
        routingLayer.removeAllFeatures();
        if (status === 'OK') {
            var route_points = [];
            var lonlat;
            for (i = 0; i < response.routes[0].overview_path.length; i++) {
                lonlat = new OpenLayers.LonLat(response.routes[0].overview_path[i].lng(), response.routes[0].overview_path[i].lat()).transform(new OpenLayers.Projection("EPSG:4326"), map.getProjection())
                route_points.push(new OpenLayers.Geometry.Point(lonlat.lon, lonlat.lat));
            }

            routingLayer.addFeatures([new OpenLayers.Feature.Vector(new OpenLayers.Geometry.LineString(route_points))]);



        } else {
            alert('Could not display directions due to: ' + status);
        }
    });
}
function setCurrentControl(_current_control) {
    current_control = _current_control;
    routingLayer.removeAllFeatures();
    RemoveMarker();
}
function addMyLocation(lon, lat, blnRemoveMarker) {
 

    if (typeof blnRemoveMarker == 'undefined') {
        blnRemoveMarker = true;
    }
    var lonlat = new OpenLayers.LonLat(lon, lat).transform(new OpenLayers.Projection("EPSG:4326"), map.getProjection());

    //alert(lonlat.lon)
    addMarker(lonlat.lon, lonlat.lat, blnRemoveMarker, "marker");
    map.setCenter(new OpenLayers.LonLat(lonlat.lon, lonlat.lat), 15);


}
var markers;
//اضافه کردن مارکر به نقشه
function addMarker(lon, lat, blnRemoveMarker, _iconName) {
    if (typeof blnRemoveMarker == 'undefined') {
        blnRemoveMarker = true;
    }
    if (blnRemoveMarker)
        RemoveMarker();

    if (markers == null) {
        markers = new OpenLayers.Layer.Markers("اماکن");
        map.addLayer(markers);
    }

    var _width = 30;
    var _height = 38;
    var size = new OpenLayers.Size(_width, _height);

    var _offset = new OpenLayers.Pixel(-(size.w / 2), -size.h);

    var iconName = "marker";
    if (typeof _iconName == 'undefined') {
        iconName = "marker";
    }
    else if (_iconName != null)
        iconName = _iconName;

    var icon = new OpenLayers.Icon('img/' + iconName + '.png', size, _offset);
    var marker = new OpenLayers.Marker(new OpenLayers.LonLat(lon, lat), icon);

    markers.addMarker(marker);
    map.setLayerIndex(markers, map.layers.length - 1);

}
//حذف مارکر موجود روی نقشه
function RemoveMarker() {
    if (markers != null)
        markers.destroy();
    markers = null;
}
