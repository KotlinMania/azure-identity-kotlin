// port-lint: source credentials/azurePipelinesCredential.rs
package io.github.kotlinmania.azure.identity.credentials.azurepipelinescredential

import io.github.kotlinmania.azure.identity.client.identityclient.IdentityClient
import io.github.kotlinmania.azure.identity.credentials.clientassertioncredential.ClientAssertionCredential
import io.github.kotlinmania.azure.identity.errors.AuthenticationError
import io.github.kotlinmania.azure.identity.errors.CredentialUnavailableError
import io.github.kotlinmania.azure.identity.util.logging.credentialLogger
import io.github.kotlinmania.azure.identity.util.tenantidutils.checkTenantId
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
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

public val CREDENTIAL_NAME: Value = Value.Str("AzurePipelinesCredential")

public val LOGGER: Value = credentialLogger(CREDENTIAL_NAME, Value.Null)

public val OIDC_API_VERSION: Value = Value.Str("7.1")

public open class AzurePipelinesCredential(
    public var clientAssertionCredential: Value,
    public var identityClient: Value,
) {
    public open fun clone(): AzurePipelinesCredential = AzurePipelinesCredential(clientAssertionCredential, identityClient)

    override fun toString(): String = "AzurePipelinesCredential(clientAssertionCredential=$clientAssertionCredential, identityClient=$identityClient)"

    public open fun constructor(ctorArgs: List<Value>) {
        val tenantId: Value = getArg(ctorArgs, 0, Value.Null)
        val clientId: Value = getArg(ctorArgs, 1, Value.Null)
        val serviceConnectionId: Value = getArg(ctorArgs, 2, Value.Null)
        val systemAccessToken: Value = getArg(ctorArgs, 3, Value.Null)
        val options: Value = getArg(ctorArgs, 4, Value.mapNew())
        if (!isTrue(clientId)) {
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: is unavailable. clientId is a required parameter.")))))))
        }
        if (!isTrue(tenantId)) {
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: is unavailable. tenantId is a required parameter.")))))))
        }
        if (!isTrue(serviceConnectionId)) {
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: is unavailable. serviceConnectionId is a required parameter.")))))))
        }
        if (!isTrue(systemAccessToken)) {
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: is unavailable. systemAccessToken is a required parameter.")))))))
        }
        // Allow these headers to be logged for troubleshooting by AzurePipelines.
        setValue(options, Value.Str("loggingOptions"), run {
            val m31 = Value.mapNew()
            mergeObject(m31, (getValue(options, Value.Str("loggingOptions"))))
            setValue(m31, Value.Str("additionalAllowedHeaderNames"), Value.from(Value.arrayFrom(listOf(Value.from((coalesce(getValue(getValue(options, Value.Str("loggingOptions")), Value.Str("additionalAllowedHeaderNames")), Value.arrayNew()))), Value.from(Value.Str("x-vss-e2eid")), Value.from(Value.Str("x-msedge-ref"))))))
            m31
        })
        this.identityClient = Value.from(IdentityClient.new(listOf(Value.from(options))))
        checkTenantId(LOGGER, tenantId)
        LOGGER.info(Value.strFrom(RustAllocString.from("Invoking AzurePipelinesCredential with tenant ID: $tenantId, client ID: $clientId, and service connection ID: $serviceConnectionId")))
        if (!isTrue(getValue(process.env, Value.Str("SYSTEM_OIDCREQUESTURI")))) {
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: is unavailable. Ensure that you're running this task in an Azure Pipeline, so that following missing system variable(s) can be defined- \"SYSTEM_OIDCREQUESTURI\"")))))))
        }
        val oidcRequestUrl: Value = Value.strFrom(RustAllocString.from((getValue(process.env, Value.Str("SYSTEM_OIDCREQUESTURI"))).toString() + "?api-version=" + OIDC_API_VERSION + "&serviceConnectionId=" + serviceConnectionId))
        LOGGER.info(Value.strFrom(RustAllocString.from("Invoking ClientAssertionCredential with tenant ID: $tenantId, client ID: $clientId and service connection ID: $serviceConnectionId")))
        this.clientAssertionCredential = Value.from(ClientAssertionCredential.new(listOf(
            Value.from(tenantId),
            Value.from(clientId),
            Value.from(Value.from({ boundArg: Value -> Value.from(this.requestOidcToken(oidcRequestUrl.clone(), systemAccessToken.clone())) })),
            Value.from(options),
        )))
    }

    /**
     * * Authenticates with Microsoft Entra ID and returns an access token if successful.
     * * If authentication fails, a (@link CredentialUnavailableError) or (@link AuthenticationError) will be thrown with the details of the failure.
     * *
     * * @param scopes - The list of scopes for which the token will have access.
     * * @param options - The options used to configure any requests this
     * *                TokenCredential implementation might make.
     */
    public open fun getToken(scopes: Value, options: Value): Value {
        if (!isTrue(this.clientAssertionCredential)) {
            val errorMessage: Value = Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: is unavailable. To use Federation Identity in Azure Pipelines, the following parameters are required - \n      tenantId,\n      clientId,\n      serviceConnectionId,\n      systemAccessToken,\n      \"SYSTEM_OIDCREQUESTURI\".      \n      See the troubleshooting guide for more information: https://aka.ms/azsdk/js/identity/azurepipelinescredential/troubleshoot"))
            LOGGER.error(errorMessage)
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(errorMessage)))))
        }
        LOGGER.info(Value.Str("Invoking getToken() of Client Assertion Credential"))
        return invokeMethod((this.clientAssertionCredential), "getToken", listOf(Value.from(scopes), Value.from(options)))
    }

    /**
     * *
     * * @param oidcRequestUrl - oidc request url
     * * @param systemAccessToken - system access token
     * * @returns OIDC token from Azure Pipelines
     */
    public open fun requestOidcToken(oidcRequestUrl: Value, systemAccessToken: Value): Value {
        LOGGER.info(Value.Str("Requesting OIDC token from Azure Pipelines..."))
        LOGGER.info(oidcRequestUrl)
        var request: Value =
            createPipelineRequest(run {
                val m32 = Value.mapNew()
                setValue(m32, Value.Str("url"), Value.from(oidcRequestUrl.clone()))
                setValue(m32, Value.Str("method"), Value.from(Value.Str("POST")))
                setValue(m32, Value.Str("headers"), Value.from(createHttpHeaders(run {
                    val m33 = Value.mapNew()
                    setValue(m33, Value.Str("Content-Type"), Value.from(Value.Str("application/json")))
                    setValue(m33, Value.Str("Authorization"), Value.from(Value.strFrom(RustAllocString.from("Bearer $systemAccessToken"))))
                    setValue(m33, Value.Str("X-TFS-FedAuthRedirect"), Value.from(Value.Str("Suppress")))
                    m33
                })))
                m32
            })
        val response: Value = invokeMethod((this.identityClient), "sendRequest", listOf(Value.from(request)))
        return handleOidcResponse(response)
    }

    public companion object {
        public fun newInstance(args: List<Value>): AzurePipelinesCredential {
            val instance = AzurePipelinesCredential(clientAssertionCredential = Value.Null, identityClient = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = AzurePipelinesCredential.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "getToken" -> Value.from(instance.getToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "requestOidcToken" -> Value.from(instance.requestOidcToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "clientAssertionCredential" -> instance.clientAssertionCredential.clone()
                        "identityClient" -> instance.identityClient.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "clientAssertionCredential" -> {
                            instance.clientAssertionCredential = v
                        }
                        "identityClient" -> {
                            instance.identityClient = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}

public fun handleOidcResponse(response: Value): Value {
    // OIDC token is present in `bodyAsText` field
    val text: Value = getValue(response, Value.Str("bodyAsText"))
    val responseDetails: Value = stringifyOidcResponse(response)
    if (!isTrue(text)) {
        LOGGER.error(Value.strFrom(RustAllocString.from((CREDENTIAL_NAME).toString() + ": Authentication Failed. Received null token from OIDC request. Response status- " + (getValue(response, Value.Str("status"))) + ". Complete response - " + responseDetails)))
        jsThrow(Value.from(AuthenticationError.new(listOf(Value.from(getValue(response, Value.Str("status"))), Value.from(run {
            val m34 = Value.mapNew()
            setValue(m34, Value.Str("error"), Value.from(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: Authentication Failed. Received null token from OIDC request."))))
            setValue(m34, Value.Str("error_description"), Value.from(Value.strFrom(RustAllocString.from("Complete response - $responseDetails. See the troubleshooting guide for more information: https://aka.ms/azsdk/js/identity/azurepipelinescredential/troubleshoot"))))
            m34
        })))))
    }
    var tryRet7: Value = Value.Null
    var tryDidRet7: Boolean = false
    val tryResult =
        tsTry(closure@{
            var result: Value = jsonParse(text)
            if (isTrue(getValue(result, Value.Str("oidcToken")))) {
                tryRet7 = Value.from(getValue(result, Value.Str("oidcToken")))
                tryDidRet7 = true
                return@closure Value.Null
            } else {
                val errorMessage: Value = Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: Authentication Failed. oidcToken field not detected in the response."))
                var errorDescription: Value = Value.Str("")
                if (!isEqual(getValue(response, Value.Str("status")), Value.Int(200L))) {
                    errorDescription = Value.strFrom(RustAllocString.from("$responseDetails. See the troubleshooting guide for more information: https://aka.ms/azsdk/js/identity/azurepipelinescredential/troubleshoot"))
                }
                LOGGER.error(errorMessage)
                LOGGER.error(errorDescription)
                jsThrow(Value.from(AuthenticationError.new(listOf(Value.from(getValue(response, Value.Str("status"))), Value.from(run {
                    val m35 = Value.mapNew()
                    setValue(m35, Value.Str("error"), Value.from(errorMessage.clone()))
                    setValue(m35, Value.Str("error_description"), Value.from(errorDescription.clone()))
                    m35
                })))))
            }
        })
    if (tryResult != null) {
        val tryErr = tryResult
        val e: Value = tryErr.clone()
        val errorDetails: Value = Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: Authentication Failed. oidcToken field not detected in the response."))
        LOGGER.error(Value.strFrom(RustAllocString.from("Response from service = " + responseDetails + ", error message = " + (getValue(e, Value.Str("message"))))))
        LOGGER.error(errorDetails)
        jsThrow(Value.from(AuthenticationError.new(listOf(Value.from(getValue(response, Value.Str("status"))), Value.from(run {
            val m36 = Value.mapNew()
            setValue(m36, Value.Str("error"), Value.from(errorDetails.clone()))
            setValue(m36, Value.Str("error_description"), Value.from(Value.strFrom(RustAllocString.from("Response from service = $responseDetails. See the troubleshooting guide for more information: https://aka.ms/azsdk/js/identity/azurepipelinescredential/troubleshoot"))))
            m36
        })))))
    }
    if (tryDidRet7) {
        return tryRet7
    }
    return Value.Null
}

public fun stringifyOidcResponse(response: Value): Value =
    jsonStringify(run {
        val m39 = Value.mapNew()
        setValue(m39, Value.Str("status"), Value.from(getValue(response, Value.Str("status"))))
        setValue(m39, Value.Str("bodyAsText"), Value.from(getValue(response, Value.Str("bodyAsText"))))
        setValue(m39, Value.Str("headers"), Value.from(run {
            val m40 = Value.mapNew()
            setValue(m40, Value.Str("x-vss-e2eid"), Value.from(getValue(response, Value.Str("headers")).get(Value.Str("x-vss-e2eid"))))
            setValue(m40, Value.Str("x-msedge-ref"), Value.from(getValue(response, Value.Str("headers")).get(Value.Str("x-msedge-ref"))))
            m40
        }))
        m39
    })
