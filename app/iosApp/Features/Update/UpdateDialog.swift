import DesignSystem
@preconcurrency import Shared
import SwiftUI

extension TLDialog {
    /// 有新版本时提醒，可以先不更新
    static func update(_ policy: VersionPolicy, update: @escaping () -> Void, later: @escaping () -> Void, skip: @escaping () -> Void) -> TLDialog {
        TLDialog(String(localized: "update.title \(policy.latest)"), message: policy.notes, actions: [
            Action(String(localized: "update.action"), press: update),
            Action(String(localized: "update.skip"), press: skip),
        ], cancel: Action(String(localized: "update.later"), press: later))
    }
}

#Preview {
    Color.surfacePage.dialog(.update(VersionPolicy(latest: "1.3.0", minimum: nil, notes: "首页支持拖动排序", url: nil)) {} later: {} skip: {})
}
