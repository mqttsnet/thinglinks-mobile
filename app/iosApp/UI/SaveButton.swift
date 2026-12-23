import SwiftUI

/// 弹出页面右上角的“保存”，提交时换成加载
struct SaveButton: ToolbarContent {
    let running: Bool
    let save: () -> Void

    var body: some ToolbarContent {
        ToolbarItem(placement: .confirmationAction) {
            if running { ProgressView() } else { Button("common.save", action: save) }
        }
    }
}
