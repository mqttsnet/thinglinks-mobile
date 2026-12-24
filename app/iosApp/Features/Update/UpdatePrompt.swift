import DesignSystem
@preconcurrency import Shared
import SwiftUI

extension Prompt {
    /// 有新版本时提醒，可以先不更新
    static func update(_ policy: VersionPolicy, update: @escaping () -> Void, later: @escaping () -> Void, skip: @escaping () -> Void) -> Prompt {
        Prompt(title: String(localized: "update.title \(policy.latest)"), detail: policy.notes, choices: [
            Choice("update.action", press: update),
            Choice("update.skip", press: skip),
            Choice("update.later", role: .cancel, press: later),
        ])
    }
}

#Preview {
    Color.surfacePage.prompt(.update(VersionPolicy(latest: "1.3.0", minimum: nil, notes: "首页支持拖动排序", url: nil)) {} later: {} skip: {})
}
