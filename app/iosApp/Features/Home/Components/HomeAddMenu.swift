import DesignSystem
import SwiftUI

/// 首页右上角的“添加”
struct HomeAddMenu: View {
    let canCreate: Bool
    @Environment(Navigator.self) private var navigator

    var body: some View {
        Menu {
            Button { navigator.path.append(.scan) } label: {
                Label { Text("scan.title") } icon: { TLIcon.scan.image }
            }
            if canCreate {
                Button { navigator.sheet = .createSpace } label: {
                    Label { Text("space.create.title") } icon: { TLIcon.plus.image }
                }
            }
            Button { navigator.path.append(.joinSpace) } label: {
                Label { Text("space.join.title") } icon: { TLIcon.key.image }
            }
        } label: {
            Label { Text("home.add") } icon: { TLIcon.plus.image }
        }
    }
}
