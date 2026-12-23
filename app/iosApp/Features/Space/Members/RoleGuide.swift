import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 说明每种角色能做什么
struct RoleGuide: View {
    var body: some View {
        SectionHeader("space.member.roles")
        TLCard(tone: .tint) {
            VStack(alignment: .leading, spacing: TLSize.space3) {
                row(.owner, "space.member.roles.owner")
                row(.admin, "space.member.roles.admin")
                row(.member, "space.member.roles.member")
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(TLSize.space4)
        }
    }

    private func row(_ role: SpaceRole, _ detail: LocalizedStringKey) -> some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(role.title).font(.subheadline.weight(.semibold))
            Text(detail).font(.footnote).foregroundStyle(.labelSecondary)
        }
        .accessibilityElement(children: .combine)
    }
}

#Preview { VStack { RoleGuide() }.padding() }
