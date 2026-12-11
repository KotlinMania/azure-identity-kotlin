// port-lint: source msal/browserFlows/msalBrowserCommon.rs
package io.github.kotlinmania.azure.identity.msal.browserflows.msalbrowsercommon

import io.github.kotlinmania.azure.identity.constants.DEFAULT_TENANT_ID
import io.github.kotlinmania.azure.identity.errors.AuthenticationRequiredError
import io.github.kotlinmania.azure.identity.errors.CredentialUnavailableError
import io.github.kotlinmania.azure.identity.msal.utils.defaultLoggerCallback
import io.github.kotlinmania.azure.identity.msal.utils.ensureValidMsalToken
import io.github.kotlinmania.azure.identity.msal.utils.getAuthority
import io.github.kotlinmania.azure.identity.msal.utils.getKnownAuthorities
import io.github.kotlinmania.azure.identity.msal.utils.getMSALLogLevel
import io.github.kotlinmania.azure.identity.msal.utils.handleMsalError
import io.github.kotlinmania.azure.identity.msal.utils.msalToPublic
import io.github.kotlinmania.azure.identity.msal.utils.publicToMsal
import io.github.kotlinmania.azure.identity.util.logging.formatSuccess
import io.github.kotlinmania.azure.identity.util.processmultitenantrequest.processMultiTenantRequest
import io.github.kotlinmania.azure.identity.util.tenantidutils.resolveAdditionallyAllowedTenantIds
import io.github.kotlinmania.azure.identity.util.tenantidutils.resolveTenantId
import io.github.kotlinmania.rustlang.alloc.alloc.Global
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.clone.clone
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

// We keep a copy of the redirect hash.
// Check if self and location object is defined.
public val IS_LOCATION_DEFINED: Value = Value.Bool(!isEqual(typeOf((selfVal)), Value.Str("undefined")) && (getValue(selfVal, Value.Str("location")) != Value.Null))

/**
 * * Generates a MSAL configuration that generally works for browsers
 */
public fun generateMsalBrowserConfiguration(options: Value): Value {
    var tenantId: Value = run {
        val orL = Value.from(getValue(options, Value.Str("tenantId")))
        if (isTrue(orL)) {
            orL
        } else {
            Value.from(DEFAULT_TENANT_ID)
        }
    }
    val authority: Value = getAuthority(tenantId, getValue(options, Value.Str("authorityHost")))
    return run {
        val m174 = Value.mapNew()
        setValue(m174, Value.Str("auth"), Value.from(run {
            val m175 = Value.mapNew()
            setValue(m175, Value.Str("clientId"), Value.from(getValue(options, Value.Str("clientId"))))
            setValue(m175, Value.Str("authority"), Value.from(authority.clone()))
            setValue(m175, Value.Str("knownAuthorities"), Value.from(getKnownAuthorities(tenantId, authority, getValue(options, Value.Str("disableInstanceDiscovery")))))
            setValue(m175, Value.Str("redirectUri"), Value.from(run {
                val orL1 = Value.from(getValue(options, Value.Str("redirectUri")))
                if (isTrue(orL1)) {
                    orL1
                } else {
                    Value.from(((if (isTrue(IS_LOCATION_DEFINED)) {
                        getValue(getValue(selfVal, Value.Str("location")), Value.Str("origin"))
                    } else {
                        Value.Null
                    })))
                }
            }))
            m175
        }))
        setValue(m174, Value.Str("cache"), Value.from(run {
            val m176 = Value.mapNew()
            setValue(m176, Value.Str("cacheLocation"), Value.from(Value.Str("sessionStorage")))
            m176
        }))
        setValue(m174, Value.Str("system"), Value.from(run {
            val m177 = Value.mapNew()
            setValue(m177, Value.Str("loggerOptions"), Value.from(run {
                val m178 = Value.mapNew()
                setValue(m178, Value.Str("loggerCallback"), Value.from(defaultLoggerCallback(getValue(options, Value.Str("logger")), Value.Str("Browser"))))
                setValue(m178, Value.Str("logLevel"), Value.from(getMSALLogLevel(getLogLevel())))
                setValue(m178, Value.Str("piiLoggingEnabled"), Value.from(getValue(getValue(options, Value.Str("loggingOptions")), Value.Str("enableUnsafeSupportLogging"))))
                m178
            }))
            m177
        }))
        m174
    }
}

/**
 * * Methods that are used by InteractiveBrowserCredential
 * * @internal
 */
public interface MsalBrowserClient {
    public fun getActiveAccount(): Value

    public fun getToken(scopes: Vec<RustAllocString, Global>, options: Value): Value
}

// We keep a copy of the redirect hash.
public val REDIRECT_HASH: Value =
    (if (isTrue(IS_LOCATION_DEFINED)) {
        getValue(getValue(selfVal, Value.Str("location")), Value.Str("hash"))
    } else {
        Value.Null
    })

/**
 * * Uses MSAL Browser 2.X for browser authentication,
 * * which uses the [Auth Code Flow](https://learn.microsoft.com/azure/active-directory/develop/v2-oauth2-auth-code-flow).
 * * @internal
 */
public fun createMsalBrowserClient(options: Value): Value {
    var getApp: Value = Value.Null
    var handleBrowserResult: Value = Value.Null
    var handleResult: Value = Value.Null
    var handleRedirect: Value = Value.Null
    var getActiveAccount: Value = Value.Null
    var login: Value = Value.Null
    var getTokenSilent: Value = Value.Null
    var getTokenInteractive: Value = Value.Null
    var getToken: Value = Value.Null
    val loginStyle: Value = getValue(options, Value.Str("loginStyle"))
    if (!isTrue(getValue(options, Value.Str("clientId")))) {
        jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.Str("A client ID is required in browsers"))))))
    }
    val clientId: Value = getValue(options, Value.Str("clientId"))
    val logger: Value = getValue(options, Value.Str("logger"))
    val tenantId: Value = resolveTenantId(logger, getValue(options, Value.Str("tenantId")), getValue(options, Value.Str("clientId")))
    val additionallyAllowedTenantIds: Value = resolveAdditionallyAllowedTenantIds(getValue(getValue(options, Value.Str("tokenCredentialOptions")), Value.Str("additionallyAllowedTenants")))
    val authorityHost: Value = getValue(options, Value.Str("authorityHost"))
    val msalConfig: Value = generateMsalBrowserConfiguration(options)
    val disableAutomaticAuthentication: Value = getValue(options, Value.Str("disableAutomaticAuthentication"))
    val loginHint: Value = getValue(options, Value.Str("loginHint"))
    var account: Value = Value.Null
    if (isTrue(getValue(options, Value.Str("authenticationRecord")))) {
        account = run {
            val m181 = Value.mapNew()
            mergeObject(m181, (getValue(options, Value.Str("authenticationRecord"))))
            setValue(m181, Value.Str("tenantId"), Value.from(tenantId.clone()))
            m181
        }
    }
    // This variable should only be used through calling `getApp` function
    var app: Value = Value.Null
    getApp = Value.from(closure@{
        if (!isTrue(app)) {
            // Prepare the MSAL application
            app = invokeMethod((msalBrowser), "createStandardPublicClientApplication", listOf(Value.from(msalConfig)))
            // setting the account right after the app is created.
            if (isTrue(account)) {
                invokeMethod((app), "setActiveAccount", listOf(Value.from(publicToMsal(account))))
            }
        }
        return@closure app
    })
    handleBrowserResult = Value.from(closure1@{ result: Value ->
        var tryRet20: Value = Value.Null
        var tryDidRet20: Boolean = false
        val tryResult =
            tsTry(closure2@{
                var msalApp: Value = getApp()
                if (isTrue(result) && isTrue(getValue(result, Value.Str("account")))) {
                    logger.info(Value.Str("MSAL Browser V2 authentication successful."))
                    invokeMethod((msalApp), "setActiveAccount", listOf(Value.from(getValue(result, Value.Str("account")))))
                    tryRet20 = Value.from(msalToPublic(clientId, getValue(result, Value.Str("account"))))
                    tryDidRet20 = true
                    return@closure2 Value.Null
                }
            })
        if (tryResult != null) {
            val tryErr = tryResult
            val e: Value = tryErr.clone()
            logger.info(Value.strFrom(RustAllocString.from("Failed to acquire token through MSAL. " + (getValue(e, Value.Str("message"))))))
        }
        if (tryDidRet20) {
            return@closure1 tryRet20
        }
        return@closure1 Value.Null
    })
    handleResult = Value.from(closure3@{ scopes: Value, result: Value, getTokenOptions: Value ->
        if (isTrue(getValue(result, Value.Str("account")))) {
            account = msalToPublic(clientId, getValue(result, Value.Str("account")))
        }
        ensureValidMsalToken(scopes, result, getTokenOptions)
        getValue(logger, Value.Str("getToken")).info(formatSuccess(scopes))
        return@closure3 run {
            val m183 = Value.mapNew()
            setValue(m183, Value.Str("token"), Value.from(getValue(result, Value.Str("accessToken"))))
            setValue(m183, Value.Str("expiresOnTimestamp"), Value.from(getValue(result, Value.Str("expiresOn")).getTime()))
            setValue(m183, Value.Str("refreshAfterTimestamp"), Value.from(getValue(result, Value.Str("refreshOn")).getTime()))
            setValue(m183, Value.Str("tokenType"), Value.from(Value.Str("Bearer")))
            m183
        }
    })
    handleRedirect = Value.from(closure4@{
        var msalApp: Value = getApp()
        return@closure4 handleBrowserResult(run {
            val orL =
                Value.from((invokeMethod((msalApp), "handleRedirectPromise", listOf(Value.from(run {
                    val m185 = Value.mapNew()
                    setValue(m185, Value.Str("hash"), Value.from(REDIRECT_HASH.clone()))
                    m185
                })))))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(Value.Null)
            }
        })
    })
    getActiveAccount = Value.from(closure5@{
        var msalApp: Value = getApp()
        var activeAccount: Value = invokeMethod((msalApp), "getActiveAccount", listOf())
        if (!isTrue(activeAccount)) {
            return@closure5 Value.Null
        }
        return@closure5 msalToPublic(clientId, activeAccount)
    })
    login = Value.from(closure6@{ scopes: Value ->
        var scopes1: Value =
            if (isNull(scopes)) {
                Value.from(Value.arrayNew())
            } else {
                scopes
            }
        var arrayScopes: Value =
            (if (
                when (scopes1) {
                    is Value.Array -> true
                    else -> false
                }
            ) {
                scopes1.clone()
            } else {
                Value.arrayFrom(listOf(Value.from(scopes1)))
            })
        var loginRequest: Value = run {
            val m187 = Value.mapNew()
            setValue(m187, Value.Str("scopes"), Value.from(arrayScopes.clone()))
            setValue(m187, Value.Str("loginHint"), Value.from(loginHint.clone()))
            m187
        }
        var msalApp: Value = getApp()
        run {
            val matchVal = (loginStyle)
            when {
                matchVal == (Value.Str("redirect")) -> {
                    run {
                        invokeMethod((app), "loginRedirect", listOf(Value.from(loginRequest)))
                        return@closure6 Value.Null
                    }
                }
                matchVal == (Value.Str("popup")) -> {
                    return@closure6 handleBrowserResult(invokeMethod((msalApp), "loginPopup", listOf(Value.from(loginRequest))))
                }
                else -> {}
            }
        }
        return@closure6 Value.Null
    })
    getTokenSilent = Value.from(closure7@{ scopes: Value, getTokenOptions: Value ->
        var activeAccount: Value = getActiveAccount()
        if (!isTrue(activeAccount)) {
            jsThrow(Value.from(AuthenticationRequiredError.new(listOf(Value.from(run {
                val m190 = Value.mapNew()
                setValue(m190, Value.Str("scopes"), Value.from(scopes.clone()))
                setValue(m190, Value.Str("getTokenOptions"), Value.from(getTokenOptions.clone()))
                setValue(m190, Value.Str("message"), Value.from(Value.Str("Silent authentication failed. We couldn't retrieve an active account from the cache.")))
                m190
            })))))
        }
        var parameters: Value = run {
            val m191 = Value.mapNew()
            setValue(m191, Value.Str("authority"), Value.from(run {
                val orL = Value.from(getValue(getTokenOptions, Value.Str("authority")))
                if (isTrue(orL)) {
                    orL
                } else {
                    Value.from(getValue(getValue(msalConfig, Value.Str("auth")), Value.Str("authority")))
                }
            }))
            setValue(m191, Value.Str("correlationId"), Value.from(getValue(getTokenOptions, Value.Str("correlationId"))))
            setValue(m191, Value.Str("claims"), Value.from(getValue(getTokenOptions, Value.Str("claims"))))
            setValue(m191, Value.Str("account"), Value.from(publicToMsal(activeAccount)))
            setValue(m191, Value.Str("forceRefresh"), Value.from(Value.Bool(false)))
            setValue(m191, Value.Str("scopes"), Value.from(scopes.clone()))
            m191
        }
        var tryRet22: Value = Value.Null
        var tryDidRet22: Boolean = false
        val tryResult =
            tsTry(closure8@{
                logger.info(Value.Str("Attempting to acquire token silently"))
                var msalApp: Value = getApp()
                var response: Value = invokeMethod((msalApp), "acquireTokenSilent", listOf(Value.from(parameters)))
                tryRet22 = Value.from(handleResult(scopes, response))
                tryDidRet22 = true
                return@closure8 Value.Null
            })
        if (tryResult != null) {
            val tryErr = tryResult
            val err: Value = tryErr.clone()
            jsThrow(handleMsalError(scopes, err, options))
        }
        if (tryDidRet22) {
            return@closure7 tryRet22
        }
        return@closure7 Value.Null
    })
    getTokenInteractive = Value.from(closure9@{ scopes: Value, getTokenOptions: Value ->
        var activeAccount: Value = getActiveAccount()
        if (!isTrue(activeAccount)) {
            jsThrow(Value.from(AuthenticationRequiredError.new(listOf(Value.from(run {
                val m195 = Value.mapNew()
                setValue(m195, Value.Str("scopes"), Value.from(scopes.clone()))
                setValue(m195, Value.Str("getTokenOptions"), Value.from(getTokenOptions.clone()))
                setValue(m195, Value.Str("message"), Value.from(Value.Str("Silent authentication failed. We couldn't retrieve an active account from the cache.")))
                m195
            })))))
        }
        var parameters: Value = run {
            val m196 = Value.mapNew()
            setValue(m196, Value.Str("authority"), Value.from(run {
                val orL = Value.from(getValue(getTokenOptions, Value.Str("authority")))
                if (isTrue(orL)) {
                    orL
                } else {
                    Value.from(getValue(getValue(msalConfig, Value.Str("auth")), Value.Str("authority")))
                }
            }))
            setValue(m196, Value.Str("correlationId"), Value.from(getValue(getTokenOptions, Value.Str("correlationId"))))
            setValue(m196, Value.Str("claims"), Value.from(getValue(getTokenOptions, Value.Str("claims"))))
            setValue(m196, Value.Str("account"), Value.from(publicToMsal(activeAccount)))
            setValue(m196, Value.Str("loginHint"), Value.from(loginHint.clone()))
            setValue(m196, Value.Str("scopes"), Value.from(scopes.clone()))
            m196
        }
        var msalApp: Value = getApp()
        run {
            val matchVal = (loginStyle)
            when {
                matchVal == (Value.Str("redirect")) -> {
                    // This will go out of the page.
                    // Once the InteractiveBrowserCredential is initialized again,
                    // we'll load the MSAL account in the constructor.
                    invokeMethod((msalApp), "acquireTokenRedirect", listOf(Value.from(parameters)))
                    return@closure9 run {
                        val m197 = Value.mapNew()
                        setValue(m197, Value.Str("token"), Value.from(Value.Str("")))
                        setValue(m197, Value.Str("expiresOnTimestamp"), Value.from(Value.Int(0L)))
                        setValue(m197, Value.Str("tokenType"), Value.from(Value.Str("Bearer")))
                        m197
                    }
                }
                matchVal == (Value.Str("popup")) -> {
                    return@closure9 handleResult(scopes, invokeMethod((app), "acquireTokenPopup", listOf(Value.from(parameters))))
                }
                else -> {}
            }
        }
        return@closure9 Value.Null
    })
    getToken = Value.from(closure10@{ scopes: Value, getTokenOptions: Value ->
        var getTokenOptions1: Value =
            if (isNull(getTokenOptions)) {
                Value.from(Value.mapNew())
            } else {
                getTokenOptions
            }
        var getTokenTenantId: Value = run {
            val orL = Value.from(processMultiTenantRequest(tenantId, getTokenOptions1, additionallyAllowedTenantIds, Value.Null))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(tenantId)
            }
        }
        if (!isTrue(getValue(getTokenOptions1, Value.Str("authority")))) {
            setValue(getTokenOptions1, Value.Str("authority"), getAuthority(getTokenTenantId, authorityHost))
        }
        // We ensure that redirection is handled at this point.
        handleRedirect()
        if (!isTrue((getActiveAccount())) && !(disableAutomaticAuthentication.asBool() == true)) {
            login(scopes)
        }
        var tryRet24: Value = Value.Null
        var tryDidRet24: Boolean = false
        val tryResult =
            tsTry(closure11@{
                tryRet24 = Value.from(getTokenSilent(scopes, getTokenOptions1))
                tryDidRet24 = true
                return@closure11 Value.Null
            })
        if (tryResult != null) {
            val tryErr = tryResult
            val err: Value = tryErr.clone()
            if (!isEqual(getValue(err, Value.Str("name")), Value.Str("AuthenticationRequiredError"))) {
                jsThrow(err)
            }
            if (isTrue(getValue(getTokenOptions1, Value.Str("disableAutomaticAuthentication")))) {
                jsThrow(Value.from(AuthenticationRequiredError.new(listOf(Value.from(run {
                    val m199 = Value.mapNew()
                    setValue(m199, Value.Str("scopes"), Value.from(scopes.clone()))
                    setValue(m199, Value.Str("getTokenOptions"), Value.from(getTokenOptions1.clone()))
                    setValue(m199, Value.Str("message"), Value.from(Value.Str("Automatic authentication has been disabled. You may call the authenticate() method.")))
                    m199
                })))))
            }
            logger.info(Value.strFrom(RustAllocString.from("Silent authentication failed, falling back to interactive method $loginStyle")))
            return@closure10 getTokenInteractive(scopes, getTokenOptions1)
        }
        if (tryDidRet24) {
            return@closure10 tryRet24
        }
        return@closure10 Value.Null
    })
    return run {
        val m200 = Value.mapNew()
        setValue(m200, Value.Str("getActiveAccount"), Value.from(getActiveAccount.clone()))
        setValue(m200, Value.Str("getToken"), Value.from(getToken.clone()))
        m200
    }
}
