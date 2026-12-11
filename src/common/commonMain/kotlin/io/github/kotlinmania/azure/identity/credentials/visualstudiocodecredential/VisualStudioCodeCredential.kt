// port-lint: source credentials/visualStudioCodeCredential.rs
package io.github.kotlinmania.azure.identity.credentials.visualstudiocodecredential

import io.github.kotlinmania.azure.identity.errors.CredentialUnavailableError
import io.github.kotlinmania.azure.identity.msal.nodeflows.msalclient.createMsalClient
import io.github.kotlinmania.azure.identity.msal.nodeflows.msalplugins.VS_CODE_AUTH_RECORD_PATH
import io.github.kotlinmania.azure.identity.msal.nodeflows.msalplugins.hasVSCodePlugin
import io.github.kotlinmania.azure.identity.msal.utils.deserializeAuthenticationRecord
import io.github.kotlinmania.azure.identity.util.logging.credentialLogger
import io.github.kotlinmania.azure.identity.util.logging.formatError
import io.github.kotlinmania.azure.identity.util.processmultitenantrequest.processMultiTenantRequest
import io.github.kotlinmania.azure.identity.util.scopeutils.ensureScopes
import io.github.kotlinmania.azure.identity.util.tenantidutils.checkTenantId
import io.github.kotlinmania.azure.identity.util.tenantidutils.resolveAdditionallyAllowedTenantIds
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

public val COMMON_TENANT_ID: Value = Value.Str("common")

public val VS_CODE_CLIENT_ID: Value = Value.Str("aebc6443-996d-45c2-90f0-388ff96faa56")

public val LOGGER: Value = credentialLogger(Value.Str("VisualStudioCodeCredential"), Value.Null)

// Map of unsupported Tenant IDs and the errors we will be throwing.
public val UNSUPPORTED_TENANT_IDS: Value =
    run {
        val m152 = Value.mapNew()
        setValue(m152, Value.Str("adfs"), Value.from(Value.Str("The VisualStudioCodeCredential does not support authentication with ADFS tenants.")))
        m152
    }

public fun checkUnsupportedTenant(tenantId: Value) {
    // If the Tenant ID isn't supported, we throw.
    val unsupportedTenantError: Value = getValue(UNSUPPORTED_TENANT_IDS, tenantId)
    if (isTrue(unsupportedTenantError)) {
        jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(unsupportedTenantError)))))
    }
}

public open class VisualStudioCodeCredential(
    public var tenantId: Value,
    public var additionallyAllowedTenantIds: Value,
    public var msalClient: Value,
    public var options: Value,
    public var preparePromise: Value,
) {
    public open fun clone(): VisualStudioCodeCredential = VisualStudioCodeCredential(tenantId, additionallyAllowedTenantIds, msalClient, options, preparePromise)

    override fun toString(): String = "VisualStudioCodeCredential(tenantId=$tenantId, additionallyAllowedTenantIds=$additionallyAllowedTenantIds, msalClient=$msalClient, options=$options, preparePromise=$preparePromise)"

    public open fun constructor(ctorArgs: List<Value>) {
        val options: Value = getArg(ctorArgs, 0, Value.Null)
        this.options = run {
            val orL = Value.from(options)
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(Value.mapNew())
            }
        }
        if (isTrue(options) && isTrue(getValue(options, Value.Str("tenantId")))) {
            checkTenantId(LOGGER, getValue(options, Value.Str("tenantId")))
            this.tenantId = getValue(options, Value.Str("tenantId"))
        } else {
            this.tenantId = COMMON_TENANT_ID
        }
        this.additionallyAllowedTenantIds = resolveAdditionallyAllowedTenantIds(getValue(options, Value.Str("additionallyAllowedTenants")))
        checkUnsupportedTenant(this.tenantId)
    }

    /**
     * * Runs preparations for any further getToken request:
     * *   - Validates that the plugin is available.
     * *   - Loads the authentication record from VSCode if available.
     * *   - Creates the MSAL client with the loaded plugin and authentication record.
     */
    public open fun prepare(scopes: Value): Value {
        var tenantId: Value = run {
            val orL = Value.from(processMultiTenantRequest(this.tenantId, this.options, this.additionallyAllowedTenantIds, LOGGER))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(this.tenantId)
            }
        }
        if (!isTrue(hasVSCodePlugin()) || !isTrue(VS_CODE_AUTH_RECORD_PATH)) {
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(add(add(add(Value.Str("Visual Studio Code Authentication is not available."), Value.Str(" Ensure you have have Azure Resources Extension installed in VS Code,")), Value.Str(" signed into Azure via VS Code, installed the @azure/identity-vscode package,")), Value.Str(" and properly configured the extension.")))))))
        }
        // Load the authentication record directly from the path
        val authenticationRecord: Value = this.loadAuthRecord(VS_CODE_AUTH_RECORD_PATH.clone(), scopes)
        this.msalClient = createMsalClient(VS_CODE_CLIENT_ID, tenantId, run {
            val m153 = Value.mapNew()
            mergeObject(m153, (this.options))
            setValue(m153, Value.Str("isVSCodeCredential"), Value.from(Value.Bool(true)))
            setValue(m153, Value.Str("brokerOptions"), Value.from(run {
                val m154 = Value.mapNew()
                setValue(m154, Value.Str("enabled"), Value.from(Value.Bool(true)))
                setValue(m154, Value.Str("parentWindowHandle"), Value.from(Value.bytesNew(listOf(Value.from(Value.Int(0L))))))
                setValue(m154, Value.Str("useDefaultBrokerAccount"), Value.from(Value.Bool(true)))
                m154
            }))
            setValue(m153, Value.Str("authenticationRecord"), Value.from(authenticationRecord.clone()))
            m153
        })
        return Value.Null
    }

    /**
     * * Runs preparations for any further getToken, but only once.
     */
    public open fun prepareOnce(scopes: Value): Value {
        if (!isTrue(this.preparePromise)) {
            this.preparePromise = this.prepare(scopes)
        }
        return this.preparePromise
    }

    /**
     * * Returns the token found by searching VSCode's authentication cache or
     * * returns null if no token could be found.
     * *
     * * @param scopes - The list of scopes for which the token will have access.
     * * @param options - The options used to configure any requests this
     * *                `TokenCredential` implementation might make.
     */
    public open fun getToken(scopes: Value, options: Value): Value {
        // Load the plugin and authentication record only once
        val scopeArray: Value = ensureScopes(scopes)
        this.prepareOnce(scopeArray.clone())
        if (!isTrue(this.msalClient)) {
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(add(add(add(Value.Str("Visual Studio Code Authentication failed to initialize."), Value.Str(" Ensure you have have Azure Resources Extension installed in VS Code,")), Value.Str(" signed into Azure via VS Code, installed the @azure/identity-vscode package,")), Value.Str(" and properly configured the extension.")))))))
        }
        return invokeMethod((this.msalClient), "getTokenByInteractiveRequest", listOf(Value.from(scopeArray), Value.from(run {
            val m155 = Value.mapNew()
            mergeObject(m155, (options))
            setValue(m155, Value.Str("disableAutomaticAuthentication"), Value.from(Value.Bool(true)))
            m155
        })))
    }

    /**
     * * Loads the authentication record from the specified path.
     * * @param authRecordPath - The path to the authentication record file.
     * * @param scopes - The list of scopes for which the token will have access.
     * * @returns The authentication record or undefined if loading fails.
     */
    public open fun loadAuthRecord(authRecordPath: Value, scopes: Value): Value {
        var tryRet18: Value = Value.Null
        var tryDidRet18: Boolean = false
        val tryResult =
            tsTry(closure@{
                var authRecordContent: Value =
                    readFile(authRecordPath, run {
                        val m1561 = Value.mapNew()
                        setValue(m1561, Value.Str("encoding"), Value.from(Value.Str("utf8")))
                        m1561
                    })
                tryRet18 = Value.from(deserializeAuthenticationRecord(authRecordContent))
                tryDidRet18 = true
                return@closure Value.Null
            })
        if (tryResult != null) {
            val tryErr = tryResult
            val error: Value = tryErr.clone()
            getValue(LOGGER, Value.Str("getToken")).info(formatError(scopes, error))
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(add(add(add(Value.Str("Cannot load authentication record in Visual Studio Code."), Value.Str(" Ensure you have have Azure Resources Extension installed in VS Code,")), Value.Str(" signed into Azure via VS Code, installed the @azure/identity-vscode package,")), Value.Str(" and properly configured the extension.")))))))
        }
        if (tryDidRet18) {
            return tryRet18
        }
        return Value.Null
    }

    public companion object {
        public fun newInstance(args: List<Value>): VisualStudioCodeCredential {
            val instance = VisualStudioCodeCredential(tenantId = Value.Null, additionallyAllowedTenantIds = Value.Null, msalClient = Value.Null, options = Value.Null, preparePromise = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = VisualStudioCodeCredential.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "prepare" -> Value.from(instance.prepare(getValue(a, Value.Int(0L))))
                        "prepareOnce" -> Value.from(instance.prepareOnce(getValue(a, Value.Int(0L))))
                        "getToken" -> Value.from(instance.getToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "loadAuthRecord" -> Value.from(instance.loadAuthRecord(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "tenantId" -> instance.tenantId.clone()
                        "additionallyAllowedTenantIds" -> instance.additionallyAllowedTenantIds.clone()
                        "msalClient" -> instance.msalClient.clone()
                        "options" -> instance.options.clone()
                        "preparePromise" -> instance.preparePromise.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "tenantId" -> {
                            instance.tenantId = v
                        }
                        "additionallyAllowedTenantIds" -> {
                            instance.additionallyAllowedTenantIds = v
                        }
                        "msalClient" -> {
                            instance.msalClient = v
                        }
                        "options" -> {
                            instance.options = v
                        }
                        "preparePromise" -> {
                            instance.preparePromise = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}
