// port-lint: source credentials/managedIdentityCredential/utils.rs
package io.github.kotlinmania.azure.identity.credentials.managedidentitycredential.utils

import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.slice.asArray
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len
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

// Copyright (c) Microsoft Corporation.
// Licensed under the MIT License.
public val DEFAULT_SCOPE_SUFFIX: Value = Value.Str("/.default")

/**
 * * Error message for Service Fabric Managed Identity environment.
 */
public val SERVICE_FABRIC_ERROR_MESSAGE: Value = Value.Str("Specifying a `clientId` or `resourceId` is not supported by the Service Fabric managed identity environment. The managed identity configuration is determined by the Service Fabric cluster resource configuration. See https://aka.ms/servicefabricmi for more information")

/**
 * * Most MSIs send requests to the IMDS endpoint, or a similar endpoint.
 * * These are GET requests that require sending a `resource` parameter on the query.
 * * This resource can be derived from the scopes received through the getToken call, as long as only one scope is received.
 * * Multiple scopes assume that the resulting token will have access to multiple resources, which won't be the case.
 * *
 * * For that reason, when we encounter multiple scopes, we return undefined.
 * * It's up to the individual MSI implementations to throw the errors (which helps us provide less generic errors).
 */
public fun mapScopesToResource(scopes: Value): Value {
    var scope: Value = Value.Str("")
    if (
        when (scopes) {
            is Value.Array -> true
            else -> false
        }
    ) {
        if (!isEqual(Value.Int(scopes.len().toLong()), Value.Int(1L))) {
            return Value.Null
        }
        scope = ((scopes
            .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)
    } else if (
        when (scopes) {
            is Value.Str -> true
            else -> false
        }
    ) {
        scope = scopes
    }
    if (!isTrue((endsWith(scope, DEFAULT_SCOPE_SUFFIX)))) {
        return scope
    }
    return invokeMethod((scope), "substr", listOf(Value.from(Value.Int(0L)), Value.from(scope.lastIndexOf(DEFAULT_SCOPE_SUFFIX))))
}

/**
 * * Internal type roughly matching the raw responses of the authentication endpoints.
 * *
 * * @internal
 */
public open class TokenResponseParsedBody(
    public var accessToken: RustAllocString?,
    public var refreshToken: RustAllocString?,
    public var expiresIn: Double,
    public var expiresOn: Value,
    public var refreshOn: Value,
) {
    public open fun clone(): TokenResponseParsedBody = TokenResponseParsedBody(accessToken, refreshToken, expiresIn, expiresOn, refreshOn)

    override fun toString(): String = "TokenResponseParsedBody(accessToken=$accessToken, refreshToken=$refreshToken, expiresIn=$expiresIn, expiresOn=$expiresOn, refreshOn=$refreshOn)"

    public companion object
}

/**
 * * Given a token response, return the expiration timestamp as the number of milliseconds from the Unix epoch.
 * * @param body - A parsed response body from the authentication endpoint.
 */
public fun parseExpirationTimestamp(body: Value): Value {
    if (
        when (getValue(body, Value.Str("expires_on"))) {
            is Value.Int -> true
            is Value.Float -> true
            else -> false
        }
    ) {
        return multiply(getValue(body, Value.Str("expires_on")), Value.Int(1000L))
    }
    if (
        when (getValue(body, Value.Str("expires_on"))) {
            is Value.Str -> true
            else -> false
        }
    ) {
        val asNumber: Value = toNumber((getValue(body, Value.Str("expires_on"))))
        if (!isTrue(isNaN(asNumber))) {
            return multiply(asNumber, Value.Int(1000L))
        }
        val asDate: Value = Date.parse(getValue(body, Value.Str("expires_on")))
        if (!isTrue(isNaN(asDate))) {
            return asDate
        }
    }
    if (
        when (getValue(body, Value.Str("expires_in"))) {
            is Value.Int -> true
            is Value.Float -> true
            else -> false
        }
    ) {
        return add(Value.Int(dateNowMs()), multiply(getValue(body, Value.Str("expires_in")), Value.Int(1000L)))
    }
    jsThrow(Value.strFrom(RustAllocString.from("Failed to parse token expiration from body. expires_in=\"" + (getValue(body, Value.Str("expires_in"))) + "\", expires_on=\"" + (getValue(body, Value.Str("expires_on"))) + "\"")))
}

/**
 * * Given a token response, return the expiration timestamp as the number of milliseconds from the Unix epoch.
 * * @param body - A parsed response body from the authentication endpoint.
 */
public fun parseRefreshTimestamp(body: Value): Value {
    if (isTrue(getValue(body, Value.Str("refresh_on")))) {
        if (
            when (getValue(body, Value.Str("refresh_on"))) {
                is Value.Int -> true
                is Value.Float -> true
                else -> false
            }
        ) {
            return multiply(getValue(body, Value.Str("refresh_on")), Value.Int(1000L))
        }
        if (
            when (getValue(body, Value.Str("refresh_on"))) {
                is Value.Str -> true
                else -> false
            }
        ) {
            val asNumber: Value = toNumber((getValue(body, Value.Str("refresh_on"))))
            if (!isTrue(isNaN(asNumber))) {
                return multiply(asNumber, Value.Int(1000L))
            }
            val asDate: Value = Date.parse(getValue(body, Value.Str("refresh_on")))
            if (!isTrue(isNaN(asDate))) {
                return asDate
            }
        }
        jsThrow(Value.strFrom(RustAllocString.from("Failed to parse refresh_on from body. refresh_on=\"" + (getValue(body, Value.Str("refresh_on"))) + "\"")))
    } else {
        return Value.Null
    }
    return Value.Null
}
