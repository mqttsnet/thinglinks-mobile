import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 标出这是开发包还是测试包，避免当成正式包。生产环境不显示
struct EnvironmentBadge: View {
    let environment: AppEnvironment
    let version: String

    var body: some View {
        if let text {
            Text(text).font(.footnote).foregroundStyle(Color.textSecondary).frame(maxWidth: .infinity)
        }
    }

    private var text: LocalizedStringKey? {
        switch environment {
        case .dev: "environment.dev \(version)"
        case .test: "environment.test \(version)"
        case .prod: nil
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
