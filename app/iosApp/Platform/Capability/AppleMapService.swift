import MapKit

struct AppleMapService: MapService {
    let available = true

    func open(latitude: Double, longitude: Double, name: String) async -> CapabilityResult<Void> {
        let item = MKMapItem(placemark: MKPlacemark(coordinate: CLLocationCoordinate2D(latitude: latitude, longitude: longitude)))
        item.name = name
        // 用户可能删掉了“地图”
        return item.openInMaps() ? .success(()) : .unsupported
    }
}
