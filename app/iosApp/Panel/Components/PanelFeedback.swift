import DesignSystem
import SwiftUI

/// 命令的进展，成功后不显示
struct PanelFeedback: View {
    let state: CommandState?

    var body: some View {
        content
            .font(.footnote)
            .onChange(of: state) { _, state in
                if state == .failed { announce("panel.command.failed") }
                if state == .timeout { announce("panel.command.timeout") }
            }
    }

    @ViewBuilder
    private var content: some View {
        switch state {
        case .waiting: Text("panel.command.waiting").foregroundStyle(.labelSecondary)
        case .failed: Text("panel.command.failed").foregroundStyle(Color.dangerText)
        case .timeout: Text("panel.command.timeout").foregroundStyle(Color.warnText)
        case .success, nil: EmptyView()
        }
    }

    private func announce(_ message: String.LocalizationValue) {
        AccessibilityNotification.Announcement(String(localized: message)).post()
    }
}

#Preview {
    VStack(alignment: .leading, spacing: TLSize.space3) {
        PanelFeedback(state: .waiting)
        PanelFeedback(state: .failed)
        PanelFeedback(state: .timeout)
    }
}
