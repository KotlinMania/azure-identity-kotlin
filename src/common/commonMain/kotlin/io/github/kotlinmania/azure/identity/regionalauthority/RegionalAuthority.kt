// port-lint: source regionalAuthority.rs
package io.github.kotlinmania.azure.identity.regionalauthority

import io.github.kotlinmania.tsruntime.*
import io.github.kotlinmania.tsruntime.ALL_OPERATION_METHODS
import io.github.kotlinmania.tsruntime.AUTH_TYPE_IS_NOT_SUPPORTED
import io.github.kotlinmania.tsruntime.AbortController
import io.github.kotlinmania.tsruntime.AbortError
import io.github.kotlinmania.tsruntime.AdaptiveCardGenerator
import io.github.kotlinmania.tsruntime.AdaptiveCardUpdateStrategy
import io.github.kotlinmania.tsruntime.AdmZip
import io.github.kotlinmania.tsruntime.Ajv
import io.github.kotlinmania.tsruntime.ApiSpecErrorType
import io.github.kotlinmania.tsruntime.AppManifestUtils
import io.github.kotlinmania.tsruntime.AsyncLocalStorage
import io.github.kotlinmania.tsruntime.Base64
import io.github.kotlinmania.tsruntime.BigInt
import io.github.kotlinmania.tsruntime.BlobServiceClient
import io.github.kotlinmania.tsruntime.Buffer
import io.github.kotlinmania.tsruntime.CONVERT_SWAGGER_TO_OPEN_API
import io.github.kotlinmania.tsruntime.Client
import io.github.kotlinmania.tsruntime.Cryptr
import io.github.kotlinmania.tsruntime.Date
import io.github.kotlinmania.tsruntime.DeclarativeAgentManifestConverter
import io.github.kotlinmania.tsruntime.DeclarativeAgentManifestWrapper
import io.github.kotlinmania.tsruntime.DeclarativeCopilotCapabilityName
import io.github.kotlinmania.tsruntime.Error
import io.github.kotlinmania.tsruntime.FormData
import io.github.kotlinmania.tsruntime.Handlebars
import io.github.kotlinmania.tsruntime.Headers
import io.github.kotlinmania.tsruntime.HttpsProxyAgent
import io.github.kotlinmania.tsruntime.IndentationText
import io.github.kotlinmania.tsruntime.Infinity
import io.github.kotlinmania.tsruntime.JSON
import io.github.kotlinmania.tsruntime.M365SpecParserConstantString
import io.github.kotlinmania.tsruntime.M365SpecParserUtils
import io.github.kotlinmania.tsruntime.MISSING_OPERATION_ID
import io.github.kotlinmania.tsruntime.ManagementApiVersions
import io.github.kotlinmania.tsruntime.ManifestFileNotFoundError
import io.github.kotlinmania.tsruntime.ManifestFileReferenceOutsideManifestDirectoryError
import io.github.kotlinmania.tsruntime.ManifestInvalidFunctionError
import io.github.kotlinmania.tsruntime.ManifestInvalidFunctionParameterError
import io.github.kotlinmania.tsruntime.ManifestMissingEnvironmentVariablesError
import io.github.kotlinmania.tsruntime.ManifestReadFileError
import io.github.kotlinmania.tsruntime.ManifestType
import io.github.kotlinmania.tsruntime.ManifestUnsupportedFileFormatError
import io.github.kotlinmania.tsruntime.ManifestUtil
import io.github.kotlinmania.tsruntime.Math
import io.github.kotlinmania.tsruntime.Number
import io.github.kotlinmania.tsruntime.OPEN_API31CONVERT_TO30
import io.github.kotlinmania.tsruntime.OPERATION_ID_CONTAINS_SPECIAL_CHARACTERS
import io.github.kotlinmania.tsruntime.Object
import io.github.kotlinmania.tsruntime.OpenApiSpecVersion
import io.github.kotlinmania.tsruntime.Project
import io.github.kotlinmania.tsruntime.Promise
import io.github.kotlinmania.tsruntime.Proxy
import io.github.kotlinmania.tsruntime.REGISTRATION_ID_POSTFIX
import io.github.kotlinmania.tsruntime.ResourceManagementClient
import io.github.kotlinmania.tsruntime.RestError
import io.github.kotlinmania.tsruntime.SSEClientTransport
import io.github.kotlinmania.tsruntime.ServiceClient
import io.github.kotlinmania.tsruntime.SpecParser
import io.github.kotlinmania.tsruntime.SpecParserError
import io.github.kotlinmania.tsruntime.StorageManagementClient
import io.github.kotlinmania.tsruntime.StreamableHTTPClientTransport
import io.github.kotlinmania.tsruntime.SubscriptionClient
import io.github.kotlinmania.tsruntime.Symbol
import io.github.kotlinmania.tsruntime.SyntaxError
import io.github.kotlinmania.tsruntime.SyntaxKind
import io.github.kotlinmania.tsruntime.TeamsManifestConverter
import io.github.kotlinmania.tsruntime.TeamsManifestWrapper
import io.github.kotlinmania.tsruntime.TextDecoder
import io.github.kotlinmania.tsruntime.TunnelManagementHttpClient
import io.github.kotlinmania.tsruntime.URL
import io.github.kotlinmania.tsruntime.URLSearchParams
import io.github.kotlinmania.tsruntime.ValidationStatus
import io.github.kotlinmania.tsruntime.Value
import io.github.kotlinmania.tsruntime.VariableDeclarationKind
import io.github.kotlinmania.tsruntime.WeakMap
import io.github.kotlinmania.tsruntime.WeakSet
import io.github.kotlinmania.tsruntime.WebSiteManagementClient
import io.github.kotlinmania.tsruntime.X509Certificate
import io.github.kotlinmania.tsruntime.asn1
import io.github.kotlinmania.tsruntime.assign
import io.github.kotlinmania.tsruntime.axiosModule
import io.github.kotlinmania.tsruntime.axiosRetry
import io.github.kotlinmania.tsruntime.basename
import io.github.kotlinmania.tsruntime.cancelToken
import io.github.kotlinmania.tsruntime.checkServerUrl
import io.github.kotlinmania.tsruntime.computeArtifactDigest
import io.github.kotlinmania.tsruntime.consumerOperation
import io.github.kotlinmania.tsruntime.cp
import io.github.kotlinmania.tsruntime.deepDiff
import io.github.kotlinmania.tsruntime.deflateSync
import io.github.kotlinmania.tsruntime.detectPort
import io.github.kotlinmania.tsruntime.dirname
import io.github.kotlinmania.tsruntime.dotenv
import io.github.kotlinmania.tsruntime.draft6MetaSchema
import io.github.kotlinmania.tsruntime.ensureSymlink
import io.github.kotlinmania.tsruntime.eol
import io.github.kotlinmania.tsruntime.escape
import io.github.kotlinmania.tsruntime.expandEnvironmentVariable
import io.github.kotlinmania.tsruntime.expandFileFunctionMacros
import io.github.kotlinmania.tsruntime.extname
import io.github.kotlinmania.tsruntime.extract
import io.github.kotlinmania.tsruntime.finished
import io.github.kotlinmania.tsruntime.fromJSON
import io.github.kotlinmania.tsruntime.getAuthArray
import io.github.kotlinmania.tsruntime.getEnvironmentVariables
import io.github.kotlinmania.tsruntime.getKiotaTree
import io.github.kotlinmania.tsruntime.getSafeRegistrationIdEnvName
import io.github.kotlinmania.tsruntime.getUri
import io.github.kotlinmania.tsruntime.glob
import io.github.kotlinmania.tsruntime.https
import io.github.kotlinmania.tsruntime.iconv
import io.github.kotlinmania.tsruntime.ignore
import io.github.kotlinmania.tsruntime.intersects
import io.github.kotlinmania.tsruntime.isAPIKeyAuthButNotInCookie
import io.github.kotlinmania.tsruntime.isAxiosError
import io.github.kotlinmania.tsruntime.isBearerTokenAuth
import io.github.kotlinmania.tsruntime.isCancel
import io.github.kotlinmania.tsruntime.isOAuthWithAuthCodeFlow
import io.github.kotlinmania.tsruntime.jsString
import io.github.kotlinmania.tsruntime.jsonPermissionList
import io.github.kotlinmania.tsruntime.kiota
import io.github.kotlinmania.tsruntime.klaw
import io.github.kotlinmania.tsruntime.load
import io.github.kotlinmania.tsruntime.lt
import io.github.kotlinmania.tsruntime.maxSatisfying
import io.github.kotlinmania.tsruntime.md
import io.github.kotlinmania.tsruntime.mime
import io.github.kotlinmania.tsruntime.mkdirs
import io.github.kotlinmania.tsruntime.nodeFs
import io.github.kotlinmania.tsruntime.officeAddinProject
import io.github.kotlinmania.tsruntime.parseHTML
import io.github.kotlinmania.tsruntime.parseYaml
import io.github.kotlinmania.tsruntime.pathExistsSync
import io.github.kotlinmania.tsruntime.pathToFileURL
import io.github.kotlinmania.tsruntime.pki
import io.github.kotlinmania.tsruntime.posix
import io.github.kotlinmania.tsruntime.privateKeyFromPem
import io.github.kotlinmania.tsruntime.promisify
import io.github.kotlinmania.tsruntime.resolveEnv
import io.github.kotlinmania.tsruntime.resolveManifest
import io.github.kotlinmania.tsruntime.rpj
import io.github.kotlinmania.tsruntime.setKiotaConfig
import io.github.kotlinmania.tsruntime.shellQuote
import io.github.kotlinmania.tsruntime.storageConfigArgs
import io.github.kotlinmania.tsruntime.stream
import io.github.kotlinmania.tsruntime.structuredClone
import io.github.kotlinmania.tsruntime.tmp
import io.github.kotlinmania.tsruntime.tsRequire
import io.github.kotlinmania.tsruntime.updateFirstLetter
import io.github.kotlinmania.tsruntime.uuidValidate
import io.github.kotlinmania.tsruntime.uuidv4
import io.github.kotlinmania.tsruntime.v4
import io.github.kotlinmania.tsruntime.valid
import io.github.kotlinmania.tsruntime.writeToPath
import io.github.kotlinmania.tsruntime.xml2js

public val REGIONAL_AUTHORITY: Value =
    run {
        val m = Value.mapNew()
        setValue(m, Value.Str("AutoDiscoverRegion"), Value.Str("AutoDiscoverRegion"))
        setValue(m, Value.Str("USWest"), Value.Str("westus"))
        setValue(m, Value.Str("USWest2"), Value.Str("westus2"))
        setValue(m, Value.Str("USCentral"), Value.Str("centralus"))
        setValue(m, Value.Str("USEast"), Value.Str("eastus"))
        setValue(m, Value.Str("USEast2"), Value.Str("eastus2"))
        setValue(m, Value.Str("USNorthCentral"), Value.Str("northcentralus"))
        setValue(m, Value.Str("USSouthCentral"), Value.Str("southcentralus"))
        setValue(m, Value.Str("USWestCentral"), Value.Str("westcentralus"))
        setValue(m, Value.Str("CanadaCentral"), Value.Str("canadacentral"))
        setValue(m, Value.Str("CanadaEast"), Value.Str("canadaeast"))
        setValue(m, Value.Str("BrazilSouth"), Value.Str("brazilsouth"))
        setValue(m, Value.Str("EuropeNorth"), Value.Str("northeurope"))
        setValue(m, Value.Str("EuropeWest"), Value.Str("westeurope"))
        setValue(m, Value.Str("UKSouth"), Value.Str("uksouth"))
        setValue(m, Value.Str("UKWest"), Value.Str("ukwest"))
        setValue(m, Value.Str("FranceCentral"), Value.Str("francecentral"))
        setValue(m, Value.Str("FranceSouth"), Value.Str("francesouth"))
        setValue(m, Value.Str("SwitzerlandNorth"), Value.Str("switzerlandnorth"))
        setValue(m, Value.Str("SwitzerlandWest"), Value.Str("switzerlandwest"))
        setValue(m, Value.Str("GermanyNorth"), Value.Str("germanynorth"))
        setValue(m, Value.Str("GermanyWestCentral"), Value.Str("germanywestcentral"))
        setValue(m, Value.Str("NorwayWest"), Value.Str("norwaywest"))
        setValue(m, Value.Str("NorwayEast"), Value.Str("norwayeast"))
        setValue(m, Value.Str("AsiaEast"), Value.Str("eastasia"))
        setValue(m, Value.Str("AsiaSouthEast"), Value.Str("southeastasia"))
        setValue(m, Value.Str("JapanEast"), Value.Str("japaneast"))
        setValue(m, Value.Str("JapanWest"), Value.Str("japanwest"))
        setValue(m, Value.Str("AustraliaEast"), Value.Str("australiaeast"))
        setValue(m, Value.Str("AustraliaSouthEast"), Value.Str("australiasoutheast"))
        setValue(m, Value.Str("AustraliaCentral"), Value.Str("australiacentral"))
        setValue(m, Value.Str("AustraliaCentral2"), Value.Str("australiacentral2"))
        setValue(m, Value.Str("IndiaCentral"), Value.Str("centralindia"))
        setValue(m, Value.Str("IndiaSouth"), Value.Str("southindia"))
        setValue(m, Value.Str("IndiaWest"), Value.Str("westindia"))
        setValue(m, Value.Str("KoreaSouth"), Value.Str("koreasouth"))
        setValue(m, Value.Str("KoreaCentral"), Value.Str("koreacentral"))
        setValue(m, Value.Str("UAECentral"), Value.Str("uaecentral"))
        setValue(m, Value.Str("UAENorth"), Value.Str("uaenorth"))
        setValue(m, Value.Str("SouthAfricaNorth"), Value.Str("southafricanorth"))
        setValue(m, Value.Str("SouthAfricaWest"), Value.Str("southafricawest"))
        setValue(m, Value.Str("ChinaNorth"), Value.Str("chinanorth"))
        setValue(m, Value.Str("ChinaEast"), Value.Str("chinaeast"))
        setValue(m, Value.Str("ChinaNorth2"), Value.Str("chinanorth2"))
        setValue(m, Value.Str("ChinaEast2"), Value.Str("chinaeast2"))
        setValue(m, Value.Str("GermanyCentral"), Value.Str("germanycentral"))
        setValue(m, Value.Str("GermanyNorthEast"), Value.Str("germanynortheast"))
        setValue(m, Value.Str("GovernmentUSVirginia"), Value.Str("usgovvirginia"))
        setValue(m, Value.Str("GovernmentUSIowa"), Value.Str("usgoviowa"))
        setValue(m, Value.Str("GovernmentUSArizona"), Value.Str("usgovarizona"))
        setValue(m, Value.Str("GovernmentUSTexas"), Value.Str("usgovtexas"))
        setValue(m, Value.Str("GovernmentUSDodEast"), Value.Str("usdodeast"))
        setValue(m, Value.Str("GovernmentUSDodCentral"), Value.Str("usdodcentral"))
        m
    }

/**
 * * Calculates the correct regional authority based on the supplied value
 * * and the AZURE_REGIONAL_AUTHORITY_NAME environment variable.
 * *
 * * Values will be returned verbatim, except for (@link RegionalAuthority.AutoDiscoverRegion)
 * * which is mapped to a value MSAL can understand.
 * *
 * * @internal
 */
public fun calculateRegionalAuthority(regionalAuthority: Value): Value {
    // Note: as of today only 3 credentials support regional authority, and the parameter
    // is not exposed via the public API. Regional Authority is _only_ supported
    // via the AZURE_REGIONAL_AUTHORITY_NAME env var and _only_ for: ClientSecretCredential, ClientCertificateCredential, and ClientAssertionCredential.
    // Accepting the regionalAuthority parameter will allow us to support it in the future.
    var azureRegion: Value = regionalAuthority
    if ((azureRegion == Value.Null) && (getValue(getValue(globalThis.process, Value.Str("env")), Value.Str("AZURE_REGIONAL_AUTHORITY_NAME")) != Value.Null)) {
        azureRegion = getValue(process.env, Value.Str("AZURE_REGIONAL_AUTHORITY_NAME"))
    }
    if (isEqual(azureRegion, getValue(REGIONAL_AUTHORITY, Value.Str("AutoDiscoverRegion")))) {
        return Value.Str("AUTO_DISCOVER")
    }
    return azureRegion
}
