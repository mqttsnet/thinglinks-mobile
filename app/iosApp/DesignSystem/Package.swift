// swift-tools-version: 6.0
import PackageDescription

let package = Package(
    name: "DesignSystem",
    defaultLocalization: "zh-Hans",
    platforms: [.iOS(.v17)],
    products: [.library(name: "DesignSystem", targets: ["DesignSystem"])],
    targets: [
        .target(
            name: "DesignSystem",
            path: "Sources",
            resources: [.process("Generated/Icons.xcassets"), .process("Generated/Illustrations.xcassets"), .process("Resources")]
        ),
    ]
)
