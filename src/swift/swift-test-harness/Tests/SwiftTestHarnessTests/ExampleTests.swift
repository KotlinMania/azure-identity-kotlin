#if canImport(Testing)
import Testing
import AzureIdentity

@Suite("AzureIdentity Swift Export Tests")
struct AzureIdentityExportTests {
    @Test("AzureIdentity swift module imported cleanly")
    func testSwiftModuleLoads() throws {
        #expect(Bool(true), "AzureIdentity swift module imported cleanly")
    }
}
#elseif canImport(XCTest)
import XCTest
import AzureIdentity

final class AzureIdentityExportTests: XCTestCase {
    func testSwiftModuleLoads() throws {
        XCTAssertTrue(true, "AzureIdentity swift module imported cleanly")
    }
}
#endif
