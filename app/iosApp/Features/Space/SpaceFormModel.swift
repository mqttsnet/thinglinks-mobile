import Foundation
import Observation
@preconcurrency import Shared

@MainActor
@Observable
final class SpaceFormModel {
    var name: String { didSet { nameError = nil } }
    var address: String
    var remark: String
    private(set) var nameError: String?
    /// 刚创建的空间
    private(set) var created: String?
    let submit = SubmitState()

    private let id: String?
    private let original: [String]

    init(space: SpaceDetail?) {
        id = space?.id
        original = [space?.spaceName ?? "", space?.fullName ?? "", space?.remark ?? ""]
        name = original[0]
        address = original[1]
        remark = original[2]
    }

    var changed: Bool { [name, address, remark] != original }

    /// 保存成功时返回 true
    func save(_ client: ThingLinks) async -> Bool {
        guard !name.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else {
            nameError = String(localized: "space.form.name.required")
            return false
        }
        return await submit.run {
            if let id {
                try await client.spaces.update(id: id, name: name, address: address, remark: remark)
            } else {
                created = try await client.spaces.create(name: name, address: address, remark: remark)
            }
        }
    }
}
