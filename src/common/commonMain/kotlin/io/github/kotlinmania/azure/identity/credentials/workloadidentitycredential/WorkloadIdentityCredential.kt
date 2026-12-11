// port-lint: source credentials/workloadIdentityCredential.rs
package io.github.kotlinmania.azure.identity.credentials.workloadidentitycredential

import io.github.kotlinmania.azure.identity.credentials.clientassertioncredential.ClientAssertionCredential
import io.github.kotlinmania.azure.identity.errors.CredentialUnavailableError
import io.github.kotlinmania.azure.identity.util.certificatesutils.canParseAsX509Certificate
import io.github.kotlinmania.azure.identity.util.logging.credentialLogger
import io.github.kotlinmania.azure.identity.util.logging.processEnvVars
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

public val CREDENTIAL_NAME: Value = Value.Str("WorkloadIdentityCredential")

/**
 * * Contains the list of all supported environment variable names so that an
 * * appropriate error message can be generated when no credentials can be
 * * configured.
 * *
 * * @internal
 */
public val SUPPORTED_WORKLOAD_ENVIRONMENT_VARIABLES: Value = Value.arrayFrom(listOf(Value.from(Value.Str("AZURE_TENANT_ID")), Value.from(Value.Str("AZURE_CLIENT_ID")), Value.from(Value.Str("AZURE_FEDERATED_TOKEN_FILE"))))

public val LOGGER: Value = credentialLogger(CREDENTIAL_NAME, Value.Null)

/**
 * * Error messages for WorkloadIdentityCredential
 */
public val ERROR_MESSAGES: Value =
    run {
        val m157 = Value.mapNew()
        setValue(m157, Value.Str("FAILED_TO_PARSE_TOKEN_PROXY"), Value.from({ endpoint: Value, error: Value -> Value.strFrom(RustAllocString.from("Failed to parse custom token proxy URL \"$endpoint\": $error")) }))
        setValue(m157, Value.Str("INVALID_HTTPS_SCHEME"), Value.from({ protocol: Value -> Value.strFrom(RustAllocString.from("Custom token endpoint must use https scheme, got \"$protocol\"")) }))
        setValue(m157, Value.Str("TOKEN_ENDPOINT_NO_USER_INFO"), Value.from({ url: Value -> Value.strFrom(RustAllocString.from("Custom token endpoint URL \"$url\" must not contain user info")) }))
        setValue(m157, Value.Str("TOKEN_ENDPOINT_NO_QUERY"), Value.from({ url: Value -> Value.strFrom(RustAllocString.from("Custom token endpoint URL \"$url\" must not contain a query")) }))
        setValue(m157, Value.Str("TOKEN_ENDPOINT_NO_FRAGMENT"), Value.from({ url: Value -> Value.strFrom(RustAllocString.from("Custom token endpoint URL \"$url\" must not contain a fragment")) }))
        setValue(m157, Value.Str("CA_FILE_EMPTY"), Value.from({ file: Value -> Value.strFrom(RustAllocString.from("CA certificate file is empty: $file")) }))
        setValue(m157, Value.Str("FAILED_TO_READ_CA_FILE"), Value.from({ file: Value, error: Value -> Value.strFrom(RustAllocString.from("Failed to read CA certificate file: $file. $error")) }))
        setValue(m157, Value.Str("INVALID_CA_CERTIFICATES"), Value.from(Value.Str("Invalid CA certificate data: no valid PEM certificates found")))
        setValue(m157, Value.Str("INVALID_FILE_PATH"), Value.from({ path: Value -> Value.strFrom(RustAllocString.from("Invalid file path provided $path.")) }))
        setValue(m157, Value.Str("NO_FILE_CONTENT"), Value.from({ path: Value -> Value.strFrom(RustAllocString.from("No content on the file $path.")) }))
        setValue(m157, Value.Str("NO_CA_SOURCE"), Value.from(Value.Str("No CA certificate source specified.")))
        setValue(m157, Value.Str("CLIENT_ID_REQUIRED"), Value.from(Value.Str("clientId is a required parameter. In DefaultAzureCredential and ManagedIdentityCredential, this can be provided as an environment variable - \"AZURE_CLIENT_ID\".\n        See the troubleshooting guide for more information: https://aka.ms/azsdk/js/identity/workloadidentitycredential/troubleshoot")))
        setValue(m157, Value.Str("TENANT_ID_REQUIRED"), Value.from(Value.Str("tenantId is a required parameter. In DefaultAzureCredential and ManagedIdentityCredential, this can be provided as an environment variable - \"AZURE_TENANT_ID\".\n        See the troubleshooting guide for more information: https://aka.ms/azsdk/js/identity/workloadidentitycredential/troubleshoot")))
        setValue(m157, Value.Str("TOKEN_FILE_PATH_REQUIRED"), Value.from(Value.Str("federatedTokenFilePath is a required parameter. In DefaultAzureCredential and ManagedIdentityCredential, this can be provided as an environment variable - \"AZURE_FEDERATED_TOKEN_FILE\".\n        See the troubleshooting guide for more information: https://aka.ms/azsdk/js/identity/workloadidentitycredential/troubleshoot")))
        setValue(m157, Value.Str("TOKEN_PROXY_NOT_SET"), Value.from(Value.Str("AZURE_KUBERNETES_TOKEN_PROXY is not set but other custom endpoint-related environment variables are present")))
        setValue(m157, Value.Str("CA_FILE_AND_DATA_EXCLUSIVE"), Value.from(Value.Str("AZURE_KUBERNETES_CA_FILE and AZURE_KUBERNETES_CA_DATA are mutually exclusive. Specify only one.")))
        setValue(m157, Value.Str("MISSING_ENV_VARS"), Value.from(Value.Str("tenantId, clientId, and federatedTokenFilePath are required parameters. \n      In DefaultAzureCredential and ManagedIdentityCredential, these can be provided as environment variables - \n      \"AZURE_TENANT_ID\",\n      \"AZURE_CLIENT_ID\",\n      \"AZURE_FEDERATED_TOKEN_FILE\". See the troubleshooting guide for more information: https://aka.ms/azsdk/js/identity/workloadidentitycredential/troubleshoot")))
        m157
    }

/**
 * * @internal
 * * Parses and validates the custom token proxy endpoint URL
 */
public fun parseAndValidateCustomTokenProxy(endpoint: Value): Value {
    var tokenProxy: Value = Value.Null
    val tryResult =
        tsTry({
            tokenProxy = Value.urlNew(listOf(Value.from(endpoint)))
        })
    if (tryResult != null) {
        val tryErr = tryResult
        val error: Value = tryErr.clone()
        jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((CREDENTIAL_NAME).toString() + ": is unavailable. " + (invokeMethod((ERROR_MESSAGES), "FAILED_TO_PARSE_TOKEN_PROXY", listOf(Value.from(endpoint), Value.from(error)))))))))))
    }
    if (!isEqual(getValue(tokenProxy, Value.Str("protocol")), Value.Str("https:"))) {
        jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((CREDENTIAL_NAME).toString() + ": is unavailable. " + (invokeMethod((ERROR_MESSAGES), "INVALID_HTTPS_SCHEME", listOf(Value.from(getValue(tokenProxy, Value.Str("protocol")))))))))))))
    }
    if (isTrue(getValue(tokenProxy, Value.Str("username"))) || isTrue(getValue(tokenProxy, Value.Str("password")))) {
        jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((CREDENTIAL_NAME).toString() + ": is unavailable. " + (invokeMethod((ERROR_MESSAGES), "TOKEN_ENDPOINT_NO_USER_INFO", listOf(Value.from(Value.strFrom(RustAllocString.from("$tokenProxy")))))))))))))
    }
    if (isTrue(getValue(tokenProxy, Value.Str("search")))) {
        jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((CREDENTIAL_NAME).toString() + ": is unavailable. " + (invokeMethod((ERROR_MESSAGES), "TOKEN_ENDPOINT_NO_QUERY", listOf(Value.from(Value.strFrom(RustAllocString.from("$tokenProxy")))))))))))))
    }
    if (isTrue(getValue(tokenProxy, Value.Str("hash")))) {
        jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((CREDENTIAL_NAME).toString() + ": is unavailable. " + (invokeMethod((ERROR_MESSAGES), "TOKEN_ENDPOINT_NO_FRAGMENT", listOf(Value.from(Value.strFrom(RustAllocString.from("$tokenProxy")))))))))))))
    }
    if (!isTrue(getValue(tokenProxy, Value.Str("pathname"))) || isEqual(getValue(tokenProxy, Value.Str("pathname")), Value.Str(""))) {
        // if the path is empty, set it to "/" to avoid stripping the path from req.URL
        setValue(tokenProxy, Value.Str("pathname"), Value.Str("/"))
    }
    return Value.strFrom(RustAllocString.from("$tokenProxy"))
}

public open class WorkloadIdentityCredential(
    public var client: Value,
    public var azureFederatedTokenFileContent: Value,
    public var cacheDate: Value,
    public var federatedTokenFilePath: Value,
    public var cachedTlsSettings: Value,
    public var cachedCaData: Value,
    public var caData: Value,
    public var caFile: Value,
    public var sniName: Value,
) {
    public open fun clone(): WorkloadIdentityCredential = WorkloadIdentityCredential(client, azureFederatedTokenFileContent, cacheDate, federatedTokenFilePath, cachedTlsSettings, cachedCaData, caData, caFile, sniName)

    override fun toString(): String = "WorkloadIdentityCredential(client=$client, azureFederatedTokenFileContent=$azureFederatedTokenFileContent, cacheDate=$cacheDate, federatedTokenFilePath=$federatedTokenFilePath, cachedTlsSettings=$cachedTlsSettings, cachedCaData=$cachedCaData, caData=$caData, caFile=$caFile, sniName=$sniName)"

    public open fun constructor(ctorArgs: List<Value>) {
        val options: Value = getArg(ctorArgs, 0, Value.Null)
        // Logging environment variables for error details
        val assignedEnv: Value = join(getValue(processEnvVars(SUPPORTED_WORKLOAD_ENVIRONMENT_VARIABLES), Value.Str("assigned")), Value.Str(", "))
        LOGGER.info(Value.strFrom(RustAllocString.from("Found the following environment variables: $assignedEnv")))
        val workloadIdentityCredentialOptions: Value = coalesce(options, Value.mapNew())
        var tenantId: Value = run {
            val orL = Value.from(getValue(workloadIdentityCredentialOptions, Value.Str("tenantId")))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(getValue(process.env, Value.Str("AZURE_TENANT_ID")))
            }
        }
        var clientId: Value = run {
            val orL1 = Value.from(getValue(workloadIdentityCredentialOptions, Value.Str("clientId")))
            if (isTrue(orL1)) {
                orL1
            } else {
                Value.from(getValue(process.env, Value.Str("AZURE_CLIENT_ID")))
            }
        }
        this.federatedTokenFilePath = run {
            val orL2 = Value.from(getValue(workloadIdentityCredentialOptions, Value.Str("tokenFilePath")))
            if (isTrue(orL2)) {
                orL2
            } else {
                Value.from(getValue(process.env, Value.Str("AZURE_FEDERATED_TOKEN_FILE")))
            }
        }
        if (isTrue(tenantId)) {
            checkTenantId(LOGGER, tenantId)
        }
        if (!isTrue(clientId)) {
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((CREDENTIAL_NAME).toString() + ": is unavailable. " + (getValue(ERROR_MESSAGES, Value.Str("CLIENT_ID_REQUIRED"))))))))))
        }
        if (!isTrue(tenantId)) {
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((CREDENTIAL_NAME).toString() + ": is unavailable. " + (getValue(ERROR_MESSAGES, Value.Str("TENANT_ID_REQUIRED"))))))))))
        }
        if (!isTrue(this.federatedTokenFilePath)) {
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((CREDENTIAL_NAME).toString() + ": is unavailable. " + (getValue(ERROR_MESSAGES, Value.Str("TOKEN_FILE_PATH_REQUIRED"))))))))))
        }
        // Use identity binding mode only when enableAzureProxy is set
        if (isTrue(getValue(workloadIdentityCredentialOptions, Value.Str("enableAzureProxy")))) {
            val kubernetesTokenProxy: Value = getValue(process.env, Value.Str("AZURE_KUBERNETES_TOKEN_PROXY"))
            val kubernetesSNIName: Value = getValue(process.env, Value.Str("AZURE_KUBERNETES_SNI_NAME"))
            val kubernetesCAFile: Value = getValue(process.env, Value.Str("AZURE_KUBERNETES_CA_FILE"))
            val kubernetesCAData: Value = getValue(process.env, Value.Str("AZURE_KUBERNETES_CA_DATA"))
            if (!isTrue(kubernetesTokenProxy)) {
                // Custom token proxy is not set, while other Kubernetes-related environment variables are present,
                // this is likely a configuration issue so erroring out to avoid misconfiguration
                if (isTrue(kubernetesSNIName) || isTrue(kubernetesCAFile) || isTrue(kubernetesCAData)) {
                    jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((CREDENTIAL_NAME).toString() + ": is unavailable. " + (getValue(ERROR_MESSAGES, Value.Str("TOKEN_PROXY_NOT_SET"))))))))))
                }
                LOGGER.info(Value.Str("enableAzureProxy is true but AZURE_KUBERNETES_TOKEN_PROXY is not set, using normal authentication flow"))
            } else {
                val tokenProxy: Value = parseAndValidateCustomTokenProxy(kubernetesTokenProxy)
                // CAFile and CAData are mutually exclusive, at most one can be set.
                // If none of CAFile or CAData are set, the default system CA pool will be used.
                if (isTrue(kubernetesCAFile) && isTrue(kubernetesCAData)) {
                    jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((CREDENTIAL_NAME).toString() + ": is unavailable. " + (getValue(ERROR_MESSAGES, Value.Str("CA_FILE_AND_DATA_EXCLUSIVE"))))))))))
                }
                this.caData = kubernetesCAData
                this.caFile = kubernetesCAFile
                this.sniName = kubernetesSNIName
                // Configure client options with AKS proxy client
                val proxyClient: Value = this.createAksProxyClient(tokenProxy)
                setValue(workloadIdentityCredentialOptions, Value.Str("httpClient"), proxyClient)
                LOGGER.info(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: Using proxy client for token requests")))
            }
        }
        LOGGER.info(Value.strFrom(RustAllocString.from("Invoking ClientAssertionCredential with tenant ID: " + tenantId + ", clientId: " + (getValue(workloadIdentityCredentialOptions, Value.Str("clientId"))) + " and federated token path: [REDACTED]")))
        this.client = Value.from(ClientAssertionCredential.new(listOf(
            Value.from(tenantId),
            Value.from(clientId),
            Value.from(Value.from({ boundArg: Value -> Value.from(this.readFileContents()) })),
            Value.from(workloadIdentityCredentialOptions),
        )))
    }

    /**
     * * Creates a proxy HttpClient that intercepts token requests and redirects them to the Kubernetes endpoint
     * * Caching is handled at the credential level to persist across token requests
     */
    public open fun createAksProxyClient(tokenEndpoint: Value): Value {
        val defaultClient: Value = createDefaultHttpClient()
        // Init cached TLS settings at construction time to fail fast on misconfiguration
        this.cachedTlsSettings = this.getTlsSettings()
        return run {
            val m158 = Value.mapNew()
            setValue(m158, Value.Str("sendRequest"), Value.from(closure@{ request: Value ->
                var requestUrl = Value.urlNew(listOf(Value.from(getValue(request, Value.Str("url")))))
                LOGGER.info(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: Redirecting request to Kubernetes endpoint: $tokenEndpoint")))
                var proxyUrl = Value.urlNew(listOf(Value.from(tokenEndpoint)))
                // Remove leading slash from request path and join with proxy path
                var requestPath: Value = replaceStr(getValue(requestUrl, Value.Str("pathname")), Value.Str("/^\\//"), Value.Str(""))
                var combinedPath: Value =
                    (if (isTrue((endsWith(getValue(proxyUrl, Value.Str("pathname")), Value.Str("/"))))) {
                        add(getValue(proxyUrl, Value.Str("pathname")), requestPath)
                    } else {
                        add(add(getValue(proxyUrl, Value.Str("pathname")), Value.Str("/")), requestPath)
                    })
                // Create new URL preserving query and fragment from original request
                var newUrl = Value.urlNew(listOf(Value.from(getValue(proxyUrl, Value.Str("origin")))))
                setValue(newUrl, Value.Str("pathname"), combinedPath)
                setValue(newUrl, Value.Str("search"), getValue(requestUrl, Value.Str("search")))
                setValue(newUrl, Value.Str("hash"), getValue(requestUrl, Value.Str("hash")))
                setValue(request, Value.Str("url"), Value.strFrom(RustAllocString.from("$newUrl")))
                setValue(request, Value.Str("tlsSettings"), this.getTlsSettings())
                LOGGER.info(Value.strFrom(RustAllocString.from((CREDENTIAL_NAME).toString() + ": Sending request to " + (getValue(request, Value.Str("url"))))))
                return@closure invokeMethod((defaultClient), "sendRequest", listOf(Value.from(request)))
            }))
            m158
        }
    }

    /**
     * * Gets TLS settings for the request.
     * * Handles a few scenarios with CA data or CA file provided.
     */
    public open fun getTlsSettings(): Value {
        // No CA overrides, use default transport
        if (!isTrue(this.caData) && !isTrue(this.caFile)) {
            if (!isTrue(this.cachedTlsSettings)) {
                this.cachedTlsSettings = (if (isTrue(this.sniName)) {
                    run {
                        val m159 = Value.mapNew()
                        setValue(m159, Value.Str("servername"), Value.from(this.sniName))
                        m159
                    }
                } else {
                    Value.mapNew()
                })
            }
            return this.cachedTlsSettings
        }
        // Host provided CA bytes in AZURE_KUBERNETES_CA_DATA and can't change now
        if (!isTrue(this.caFile)) {
            if (!isTrue(this.cachedTlsSettings)) {
                if (!isTrue(canParseAsX509Certificate(this.caData))) {
                    jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((CREDENTIAL_NAME).toString() + ": is unavailable. " + (getValue(ERROR_MESSAGES, Value.Str("INVALID_CA_CERTIFICATES"))))))))))
                }
                this.cachedTlsSettings = (if (isTrue(this.sniName)) {
                    run {
                        val m160 = Value.mapNew()
                        setValue(m160, Value.Str("servername"), Value.from(this.sniName))
                        m160
                    }
                } else {
                    Value.mapNew()
                })
                setValue(this.cachedTlsSettings, Value.Str("ca"), this.caData)
            }
            return this.cachedTlsSettings
        }
        // Host provided the CA bytes in a file whose contents it can change,
        var fileContent: Value = Value.Null
        val tryResult =
            tsTry({
                fileContent = readFileSync(this.caFile)
            })
        if (tryResult != null) {
            val tryErr = tryResult
            val error: Value = tryErr.clone()
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((CREDENTIAL_NAME).toString() + ": is unavailable. " + (invokeMethod((ERROR_MESSAGES), "FAILED_TO_READ_CA_FILE", listOf(Value.from(this.caFile), Value.from(error)))))))))))
        }
        // This can happen in the middle of CA rotation
        if (isEqual(getArrayLength(fileContent), Value.Int(0L))) {
            if (!isTrue(this.cachedTlsSettings)) {
                jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((CREDENTIAL_NAME).toString() + ": is unavailable. " + (invokeMethod((ERROR_MESSAGES), "CA_FILE_EMPTY", listOf(Value.from(this.caFile)))))))))))
            }
            return this.cachedTlsSettings
        }
        // Check if CA has changed
        if (!isTrue(this.cachedCaData) || !isTrue(invokeMethod((fileContent), "equals", listOf(Value.from(this.cachedCaData))))) {
            val caDataString: Value = fileContent.toString(Value.Str("utf8"))
            if (!isTrue(canParseAsX509Certificate(caDataString))) {
                jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((CREDENTIAL_NAME).toString() + ": is unavailable. " + (getValue(ERROR_MESSAGES, Value.Str("INVALID_CA_CERTIFICATES"))))))))))
            }
            // CA has changed, rebuild the TLS settings with new CA pool
            this.cachedTlsSettings = run {
                val m161 = Value.mapNew()
                setValue(m161, Value.Str("ca"), Value.from(caDataString.clone()))
                mergeObject(m161, ((run {
                    val andL1 = Value.from(this.sniName)
                    if (isTrue(andL1)) {
                        Value.from(run {
                            val m1621 = Value.mapNew()
                            setValue(m1621, Value.Str("servername"), Value.from(this.sniName))
                            m1621
                        })
                    } else {
                        andL1
                    }
                })))
                m161
            }
            this.cachedCaData = fileContent
        }
        return this.cachedTlsSettings
    }

    /**
     * * Authenticates with Microsoft Entra ID and returns an access token if successful.
     * * If authentication fails, a (@link CredentialUnavailableError) will be thrown with the details of the failure.
     * *
     * * @param scopes - The list of scopes for which the token will have access.
     * * @param options - The options used to configure any requests this
     * *                TokenCredential implementation might make.
     */
    public open fun getToken(scopes: Value, options: Value): Value {
        if (!isTrue(this.client)) {
            val errorMessage: Value = Value.strFrom(RustAllocString.from((CREDENTIAL_NAME).toString() + ": is unavailable. " + (getValue(ERROR_MESSAGES, Value.Str("MISSING_ENV_VARS")))))
            LOGGER.info(errorMessage)
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(errorMessage)))))
        }
        LOGGER.info(Value.Str("Invoking getToken() of Client Assertion Credential"))
        return invokeMethod((this.client), "getToken", listOf(Value.from(scopes), Value.from(options)))
    }

    public open fun readFileContents(): Value {
        // Cached assertions expire after 5 minutes
        if ((this.cacheDate != Value.Null) && isGreaterThanOrEqual(subtract(Value.Int(dateNowMs()), this.cacheDate), multiply(multiply(Value.Int(1000L), Value.Int(60L)), Value.Int(5L)))) {
            this.azureFederatedTokenFileContent = Value.Null
        }
        if (!isTrue(this.federatedTokenFilePath)) {
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((CREDENTIAL_NAME).toString() + ": is unavailable. " + (invokeMethod((ERROR_MESSAGES), "INVALID_FILE_PATH", listOf(Value.from(this.federatedTokenFilePath)))))))))))
        }
        if (!isTrue(this.azureFederatedTokenFileContent)) {
            val file: Value = readFile(this.federatedTokenFilePath, Value.Str("utf8"))
            val value: Value = trim(file)
            if (!isTrue(value)) {
                jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((CREDENTIAL_NAME).toString() + ": is unavailable. " + (invokeMethod((ERROR_MESSAGES), "NO_FILE_CONTENT", listOf(Value.from(this.federatedTokenFilePath)))))))))))
            } else {
                this.azureFederatedTokenFileContent = value
                this.cacheDate = Value.Int(dateNowMs())
            }
        }
        return this.azureFederatedTokenFileContent
    }

    public companion object {
        public fun newInstance(args: List<Value>): WorkloadIdentityCredential {
            val instance = WorkloadIdentityCredential(client = Value.Null, azureFederatedTokenFileContent = Value.Null, cacheDate = Value.Null, federatedTokenFilePath = Value.Null, cachedTlsSettings = Value.Null, cachedCaData = Value.Null, caData = Value.Null, caFile = Value.Null, sniName = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = WorkloadIdentityCredential.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "createAksProxyClient" -> Value.from(instance.createAksProxyClient(getValue(a, Value.Int(0L))))
                        "getTlsSettings" -> Value.from(instance.getTlsSettings())
                        "getToken" -> Value.from(instance.getToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "readFileContents" -> Value.from(instance.readFileContents())
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "client" -> instance.client.clone()
                        "azureFederatedTokenFileContent" -> instance.azureFederatedTokenFileContent.clone()
                        "cacheDate" -> instance.cacheDate.clone()
                        "federatedTokenFilePath" -> instance.federatedTokenFilePath.clone()
                        "cachedTlsSettings" -> instance.cachedTlsSettings.clone()
                        "cachedCaData" -> instance.cachedCaData.clone()
                        "caData" -> instance.caData.clone()
                        "caFile" -> instance.caFile.clone()
                        "sniName" -> instance.sniName.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "client" -> {
                            instance.client = v
                        }
                        "azureFederatedTokenFileContent" -> {
                            instance.azureFederatedTokenFileContent = v
                        }
                        "cacheDate" -> {
                            instance.cacheDate = v
                        }
                        "federatedTokenFilePath" -> {
                            instance.federatedTokenFilePath = v
                        }
                        "cachedTlsSettings" -> {
                            instance.cachedTlsSettings = v
                        }
                        "cachedCaData" -> {
                            instance.cachedCaData = v
                        }
                        "caData" -> {
                            instance.caData = v
                        }
                        "caFile" -> {
                            instance.caFile = v
                        }
                        "sniName" -> {
                            instance.sniName = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}
