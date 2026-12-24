import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 标出这是开发包还是测试包，避免当成正式包。生产环境不显示
struct EnvironmentBadge: View {
    let environment: AppEnvironment
    let version: String

    var body: some View {
        if environment != .prod {
            Text(environment.label(version: version)).font(.footnote).foregroundStyle(Color.textSecondary).frame(maxWidth: .infinity)
        }
    }
}

extension AppEnvironment {
    /// 版本号，开发和测试环境带上环境名
    func label(version: String) -> LocalizedStringKey {
        switch self {
        case .dev: "environment.dev \(version)"
        case .test: "environment.test \(version)"
        case .prod: "about.version \(version)"
        }
    }
}

#Preview {
    VStack {
        EnvironmentBadge(environment: .dev, version: "0.1.0")
        EnvironmentBadge(environment: .test, version: "0.1.0")
        EnvironmentBadge(environment: .prod, version: "0.1.0")
    }
}
