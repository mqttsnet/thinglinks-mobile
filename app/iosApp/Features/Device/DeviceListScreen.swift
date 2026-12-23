import DesignSystem
import SwiftUI

struct DeviceListScreen: View {
    var body: some View {
        ScreenScaffold(title: "tab.device") {
            TLStateView(.empty, title: String(localized: "device.list.empty"))
        }
    }
}

#Preview { DeviceListScreen() }
