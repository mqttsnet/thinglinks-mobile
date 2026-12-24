/// 打开地图应用看位置，不在应用里显示地图，不需要定位权限
@MainActor
protocol MapService {
    /// 为 false 时页面不显示入口
    var available: Bool { get }

    /// 经纬度用国内地图通用的 GCJ-02 坐标。设备定位常用 WGS-84，要先转换，否则会偏几百米
    func open(latitude: Double, longitude: Double, name: String) async -> CapabilityResult<Void>
}
