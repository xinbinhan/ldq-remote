import XCTest
@testable import LdqStreamerCore

final class PhysicalDisplayTests: XCTestCase {
    func testPhysicalCaptureQualityChangesStreamPixelsWithoutChangingDesktopShape() {
        let low = DisplayMath.resolveStreamDimensions(displayPixelW: 3600, displayPixelH: 2338, requestedW: 1280, requestedH: 720)
        let high = DisplayMath.resolveStreamDimensions(displayPixelW: 3600, displayPixelH: 2338, requestedW: 2560, requestedH: 1440)
        XCTAssertGreaterThan(high.width, low.width)
        XCTAssertGreaterThan(high.height, low.height)
        XCTAssertLessThanOrEqual(low.width, 1280)
        XCTAssertLessThanOrEqual(low.height, 720)
        XCTAssertEqual(Double(high.width) / Double(high.height), 3600.0 / 2338.0, accuracy: 0.005)
        let native = DisplayMath.resolveStreamDimensions(displayPixelW: 1920, displayPixelH: 1080, requestedW: 3840, requestedH: 2160)
        XCTAssertEqual(native.width, 1920)
        XCTAssertEqual(native.height, 1080)
    }

    func testBrandedAndLegacyVirtualDisplayNamesAreRecognized() {
        XCTAssertEqual(resolveActiveFloatingScreenIndices(displayNames: ["Built-in", "BB远控 虚拟显示器"]), [1])
        XCTAssertEqual(resolveActiveFloatingScreenIndices(displayNames: ["LDQ 虚拟显示器", "External"]), [0])
    }

    func testCyclesMainAndExternalDisplaysInStableOrder() {
        let ids: [UInt32] = [42, 7, 21, 7, 0]
        XCTAssertEqual(DisplayMath.resolvePhysicalDisplay(displayIDs: ids, currentID: nil, mainID: 21, advance: false), 21)
        XCTAssertEqual(DisplayMath.resolvePhysicalDisplay(displayIDs: ids, currentID: 21, mainID: 21, advance: true), 7)
        XCTAssertEqual(DisplayMath.resolvePhysicalDisplay(displayIDs: Array(ids.reversed()), currentID: 7, mainID: 21, advance: true), 42)
        XCTAssertEqual(DisplayMath.resolvePhysicalDisplay(displayIDs: ids, currentID: 42, mainID: 21, advance: true), 21)
    }

    func testKeepsSelectionAcrossMediaReinitialization() {
        XCTAssertEqual(DisplayMath.resolvePhysicalDisplay(displayIDs: [1, 2], currentID: 2, mainID: 1, advance: false), 2)
    }

    func testUnpluggedOrVirtualSelectionFallsBackToMain() {
        XCTAssertEqual(DisplayMath.resolvePhysicalDisplay(displayIDs: [1, 2], currentID: 999, mainID: 1, advance: true), 1)
        XCTAssertEqual(DisplayMath.resolvePhysicalDisplay(displayIDs: [2], currentID: 1, mainID: 1, advance: false), 2)
        XCTAssertNil(DisplayMath.resolvePhysicalDisplay(displayIDs: [], currentID: 1, mainID: 1, advance: true))
    }

    func testSingleScreenIsANoop() {
        XCTAssertEqual(DisplayMath.resolvePhysicalDisplay(displayIDs: [3], currentID: 3, mainID: 3, advance: true), 3)
    }
}
