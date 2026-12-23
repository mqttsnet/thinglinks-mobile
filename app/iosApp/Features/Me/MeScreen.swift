import DesignSystem
import SwiftUI

struct MeScreen: View {
    var body: some View {
        ScreenScaffold(title: "tab.me") {
            TLStateView(.signedOut)
        }
    }
}

#Preview { MeScreen() }
