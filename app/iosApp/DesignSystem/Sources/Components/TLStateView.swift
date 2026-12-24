import SwiftUI

/// 加载、空、错误、离线、无权限、未登录的统一展示
public struct TLStateView: View {
    public enum Kind: Sendable { case loading, empty, error, offline, forbidden, signedOut }

    private let kind: Kind
    private let title: String?
    private let message: String?
    private let action: (label: String, press: () -> Void)?

    public init(_ kind: Kind, title: String? = nil, message: String? = nil, action: (label: String, press: () -> Void)? = nil) {
        self.kind = kind
        self.title = title
        self.message = message
        self.action = action
    }

    public var body: some View {
        VStack(spacing: TLSize.space2) {
            if kind == .loading {
                ProgressView().controlSize(.large).accessibilityLabel(Text("state.loading", bundle: .module))
            } else {
                icon.image
                    .resizable()
                    .frame(width: 40, height: 40)
                    .foregroundStyle(Color.textTertiary)
                    .padding(.bottom, TLSize.space2)
                    .accessibilityHidden(true)
                (title.map(Text.init(verbatim:)) ?? Text(defaultTitle, bundle: .module))
                    .font(.headline)
                    .foregroundStyle(Color.textPrimary)
                if let message { Text(message).font(.subheadline).foregroundStyle(Color.textSecondary) }
                if let action { TLButton(action.label, variant: .secondary, press: action.press).padding(.top, TLSize.space4) }
            }
        }
        .multilineTextAlignment(.center)
        .padding(TLSize.space8)
        .frame(maxWidth: .infinity)
    }

    private var icon: TLIcon {
        switch kind {
        case .loading, .empty: .devices
        case .error: .alert
        case .offline: .wifiOff
        case .forbidden: .lock
        case .signedOut: .user
        }
    }

    private var defaultTitle: LocalizedStringKey {
        switch kind {
        case .loading: "state.loading"
        case .empty: "state.nothing"
        case .error: "state.error"
        case .offline: "state.offline"
        case .forbidden: "state.forbidden"
        case .signedOut: "state.signedOut"
        }
    }
}

#Preview("错误") { TLStateView(.error, message: "请稍后重试", action: ("重试", {})) }
#Preview("加载") { TLStateView(.loading) }
#Preview("深色") { TLStateView(.offline).background(Color.surfacePage).preferredColorScheme(.dark) }
