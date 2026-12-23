import SwiftUI

/// 项目标志
public struct TLLogo: View {
    public init() {}

    public var body: some View {
        Image("logo", bundle: .module)
            .resizable()
            .scaledToFit()
            .frame(width: 78)
            .foregroundStyle(Color.logo)
            .accessibilityLabel(Text(verbatim: "ThingLinks"))
    }
}

#Preview { TLLogo().padding().background(Color.brandSoft) }
