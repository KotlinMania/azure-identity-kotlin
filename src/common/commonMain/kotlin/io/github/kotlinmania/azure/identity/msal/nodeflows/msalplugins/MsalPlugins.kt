// port-lint: source msal/nodeFlows/msalPlugins.rs
package io.github.kotlinmania.azure.identity.msal.nodeflows.msalplugins

import io.github.kotlinmania.azure.identity.constants.CACHE_CAE_SUFFIX
import io.github.kotlinmania.azure.identity.constants.CACHE_NON_CAE_SUFFIX
import io.github.kotlinmania.azure.identity.constants.DEFAULT_TOKEN_CACHE_NAME
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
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

/**
 * * Configuration for the plugins used by the MSAL node client.
 */
public open class PluginConfiguration(
    public var cache: Value,
    public var broker: Value,
) {
    public open fun clone(): PluginConfiguration = PluginConfiguration(cache, broker)

    override fun toString(): String = "PluginConfiguration(cache=$cache, broker=$broker)"

    public companion object
}

/**
 * * The current persistence provider, undefined by default.
 * * @internal
 */
public var PERSISTENCE_PROVIDER: Value = Value.Null

/**
 * * An object that allows setting the persistence provider.
 * * @internal
 */
public val MSAL_NODE_FLOW_CACHE_CONTROL: Value =
    run {
        val m280 = Value.mapNew()
        setValue(m280, Value.Str("setPersistence"), Value.Null)
        m280
    }

/**
 * * The current native broker provider, undefined by default.
 * * @internal
 */
public var NATIVE_BROKER_INFO: Value = Value.Null

/**
 * * The current VSCode auth record path, undefined by default.
 * * @internal
 */
public var VS_CODE_AUTH_RECORD_PATH: Value = Value.Null

/**
 * * The current VSCode broker, undefined by default.
 * * @internal
 */
public var VS_CODE_BROKER_INFO: Value = Value.Null

public fun hasNativeBroker(): Value = Value.from(Value.Bool(NATIVE_BROKER_INFO != Value.Null))

public fun hasVSCodePlugin(): Value = Value.from(Value.Bool((VS_CODE_AUTH_RECORD_PATH != Value.Null) && (VS_CODE_BROKER_INFO != Value.Null)))

/**
 * * An object that allows setting the native broker provider.
 * * @internal
 */
public val MSAL_NODE_FLOW_NATIVE_BROKER_CONTROL: Value =
    run {
        val m281 = Value.mapNew()
        setValue(m281, Value.Str("setNativeBroker"), Value.Null)
        m281
    }

/**
 * * An object that allows setting the VSCode credential auth record path and broker.
 * * @internal
 */
public val MSAL_NODE_FLOW_VS_CODE_CREDENTIAL_CONTROL: Value =
    run {
        val m282 = Value.mapNew()
        setValue(m282, Value.Str("setVSCodeAuthRecordPath"), Value.Null)
        setValue(m282, Value.Str("setVSCodeBroker"), Value.Null)
        m282
    }

/**
 * * Configures plugins, validating that required plugins are available and enabled.
 * *
 * * Does not create the plugins themselves, but rather returns the configuration that will be used to create them.
 * *
 * * @param options - options for creating the MSAL client
 * * @returns plugin configuration
 */
public fun generatePluginConfiguration(options: Value): Value {
    var config: Value = run {
        val m283 = Value.mapNew()
        setValue(m283, Value.Str("cache"), Value.from(Value.mapNew()))
        setValue(m283, Value.Str("broker"), Value.from(run {
            val m284 = Value.mapNew()
            mergeObject(m284, (getValue(options, Value.Str("brokerOptions"))))
            setValue(m284, Value.Str("isEnabled"), Value.from(coalesce(getValue(getValue(options, Value.Str("brokerOptions")), Value.Str("enabled")), Value.Bool(false))))
            setValue(m284, Value.Str("enableMsaPassthrough"), Value.from(coalesce(getValue(getValue(options, Value.Str("brokerOptions")), Value.Str("legacyEnableMsaPassthrough")), Value.Bool(false))))
            m284
        }))
        m283
    }
    if (isTrue(getValue(getValue(options, Value.Str("tokenCachePersistenceOptions")), Value.Str("enabled")))) {
        if ((PERSISTENCE_PROVIDER == Value.Null)) {
            jsThrow(join(Value.arrayFrom(listOf(
                Value.from(Value.Str("Persistent token caching was requested, but no persistence provider was configured.")),
                Value.from(Value.Str("You must install the identity-cache-persistence plugin package (`npm install --save @azure/identity-cache-persistence`)")),
                Value.from(Value.Str("and enable it by importing `useIdentityPlugin` from `@azure/identity` and calling")),
                Value.from(Value.Str("`useIdentityPlugin(cachePersistencePlugin)` before using `tokenCachePersistenceOptions`.")),
            )), Value.Str(" ")))
        }
        var cacheBaseName: Value = run {
            val orL = Value.from(getValue(getValue(options, Value.Str("tokenCachePersistenceOptions")), Value.Str("name")))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(DEFAULT_TOKEN_CACHE_NAME)
            }
        }
        setValue(getValue(config, Value.Str("cache")), Value.Str("cachePlugin"), PERSISTENCE_PROVIDER(run {
            val m285 = Value.mapNew()
            setValue(m285, Value.Str("name"), Value.from(Value.strFrom(RustAllocString.from("$cacheBaseName.$CACHE_NON_CAE_SUFFIX"))))
            mergeObject(m285, (getValue(options, Value.Str("tokenCachePersistenceOptions"))))
            m285
        }))
        setValue(getValue(config, Value.Str("cache")), Value.Str("cachePluginCae"), PERSISTENCE_PROVIDER(run {
            val m286 = Value.mapNew()
            setValue(m286, Value.Str("name"), Value.from(Value.strFrom(RustAllocString.from("$cacheBaseName.$CACHE_CAE_SUFFIX"))))
            mergeObject(m286, (getValue(options, Value.Str("tokenCachePersistenceOptions"))))
            m286
        }))
    }
    if (isTrue(getValue(getValue(options, Value.Str("brokerOptions")), Value.Str("enabled")))) {
        setValue(getValue(config, Value.Str("broker")), Value.Str("nativeBrokerPlugin"), getBrokerPlugin(run {
            val orL1 = Value.from(getValue(options, Value.Str("isVSCodeCredential")))
            if (isTrue(orL1)) {
                orL1
            } else {
                Value.from(Value.Bool(false))
            }
        }))
    }
    return config
}

// Broker error message templates with variables for credential and package names
public val BROKER_ERROR_TEMPLATES: Value =
    run {
        val m287 = Value.mapNew()
        setValue(m287, Value.Str("missing"), Value.from({ credentialName: Value, packageName: Value, pluginVar: Value -> join(Value.arrayFrom(listOf(
            Value.from(Value.strFrom(RustAllocString.from("$credentialName was requested, but no plugin was configured or no authentication record was found."))),
            Value.from(Value.strFrom(RustAllocString.from("You must install the $packageName plugin package (npm install --save $packageName)"))),
            Value.from(Value.Str("and enable it by importing `useIdentityPlugin` from `@azure/identity` and calling")),
            Value.from(Value.strFrom(RustAllocString.from("useIdentityPlugin($pluginVar) before using enableBroker."))),
        )), Value.Str(" ")) }))
        setValue(m287, Value.Str("unavailable"), Value.from({ credentialName: Value, packageName: Value -> join(Value.arrayFrom(listOf(
            Value.from(Value.strFrom(RustAllocString.from("$credentialName was requested, and the plugin is configured, but the broker is unavailable."))),
            Value.from(Value.strFrom(RustAllocString.from("Ensure the $credentialName plugin is properly installed and configured."))),
            Value.from(Value.Str("Check for missing native dependencies and ensure the package is properly installed.")),
            Value.from(Value.strFrom(RustAllocString.from("See the README for prerequisites on installing and using $packageName."))),
        )), Value.Str(" ")) }))
        m287
    }

// Values for VSCode and native broker configurations for error message
public val BROKER_CONFIG: Value =
    run {
        val m288 = Value.mapNew()
        setValue(m288, Value.Str("vsCode"), Value.from(run {
            val m289 = Value.mapNew()
            setValue(m289, Value.Str("credentialName"), Value.from(Value.Str("Visual Studio Code Credential")))
            setValue(m289, Value.Str("packageName"), Value.from(Value.Str("@azure/identity-vscode")))
            setValue(m289, Value.Str("pluginVar"), Value.from(Value.Str("vsCodePlugin")))
            setValue(m289, Value.Str("brokerInfo"), Value.Null)
            m289
        }))
        setValue(m288, Value.Str("native"), Value.from(run {
            val m290 = Value.mapNew()
            setValue(m290, Value.Str("credentialName"), Value.from(Value.Str("Broker for WAM")))
            setValue(m290, Value.Str("packageName"), Value.from(Value.Str("@azure/identity-broker")))
            setValue(m290, Value.Str("pluginVar"), Value.from(Value.Str("nativeBrokerPlugin")))
            setValue(m290, Value.Str("brokerInfo"), Value.Null)
            m290
        }))
        m288
    }

/**
 * * Set appropriate broker plugin based on whether VSCode or native broker is requested.
 * * @param isVSCodePlugin - true for VSCode broker, false for native broker
 * * @returns the broker plugin if available
 */
public fun getBrokerPlugin(isVSCodePlugin: Value): Value {
    val objDestr291: Value =
        getValue(BROKER_CONFIG, (if (isVSCodePlugin.asBool() == true) {
            Value.Str("vsCode")
        } else {
            Value.Str("native")
        }))
    val credentialName: Value = getValue(objDestr291, Value.Str("credentialName"))
    val packageName: Value = getValue(objDestr291, Value.Str("packageName"))
    val pluginVar: Value = getValue(objDestr291, Value.Str("pluginVar"))
    val brokerInfo: Value = getValue(objDestr291, Value.Str("brokerInfo"))
    if ((brokerInfo == Value.Null)) {
        jsThrow(invokeMethod((BROKER_ERROR_TEMPLATES), "missing", listOf(Value.from(credentialName), Value.from(packageName), Value.from(pluginVar))))
    }
    if (isEqual(getValue(getValue(brokerInfo, Value.Str("broker")), Value.Str("isBrokerAvailable")), Value.Bool(false))) {
        jsThrow(invokeMethod((BROKER_ERROR_TEMPLATES), "unavailable", listOf(Value.from(credentialName), Value.from(packageName))))
    }
    return getValue(brokerInfo, Value.Str("broker"))
}

/**
 * * Wraps generatePluginConfiguration as a writeable property for test stubbing purposes.
 */
public val MSAL_PLUGINS: Value =
    run {
        val m292 = Value.mapNew()
        setValue(m292, Value.Str("generatePluginConfiguration"), Value.from({ a0: Value -> generatePluginConfiguration(a0) }))
        m292
    }
