import DesignSystem
import SwiftUI

struct DeviceListScreen: View {
    @Environment(AppModel.self) private var app

    var body: some View {
        ScreenScaffold(title: Text(app.title(of: .device))) {
            TLStateView(.empty, title: String(localized: "device.list.empty"))
        }
    }
}

#Preview { DeviceListScreen().environment(AppModel()) }
