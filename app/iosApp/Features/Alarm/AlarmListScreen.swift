import DesignSystem
import SwiftUI

struct AlarmListScreen: View {
    var body: some View {
        ScreenScaffold(title: "tab.alarm") {
            TLStateView(.empty, title: String(localized: "alarm.list.empty"))
        }
    }
}

#Preview { AlarmListScreen() }
