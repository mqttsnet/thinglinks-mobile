import DesignSystem
import SwiftUI

struct AlarmListScreen: View {
    @Environment(AppModel.self) private var app

    var body: some View {
        ScreenScaffold(title: Text(app.title(of: .alarm))) {
            TLStateView(.empty, title: String(localized: "alarm.list.empty"))
        }
    }
}

#Preview { AlarmListScreen().environment(AppModel()) }
