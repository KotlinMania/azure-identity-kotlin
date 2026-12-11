// port-lint: source credentials/environmentCredential.rs
package io.github.kotlinmania.azure.identity.credentials.environmentcredential

import io.github.kotlinmania.azure.identity.credentials.clientcertificatecredential.ClientCertificateCredential
import io.github.kotlinmania.azure.identity.credentials.clientsecretcredential.ClientSecretCredential
import io.github.kotlinmania.azure.identity.credentials.usernamepasswordcredential.UsernamePasswordCredential
import io.github.kotlinmania.azure.identity.errors.AuthenticationError
import io.github.kotlinmania.azure.identity.errors.CredentialUnavailableError
import io.github.kotlinmania.azure.identity.util.logging.credentialLogger
import io.github.kotlinmania.azure.identity.util.logging.formatError
import io.github.kotlinmania.azure.identity.util.logging.formatSuccess
import io.github.kotlinmania.azure.identity.util.logging.processEnvVars
import io.github.kotlinmania.azure.identity.util.tenantidutils.checkTenantId
import io.github.kotlinmania.azure.identity.util.tracing.TRACING_CLIENT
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

/**
 * * Contains the list of all supported environment variable names so that an
 * * appropriate error message can be generated when no credentials can be
 * * configured.
 * *
 * * @internal
 */
public val ALL_SUPPORTED_ENVIRONMENT_VARIABLES: Value =
    Value.arrayFrom(listOf(
        Value.from(Value.Str("AZURE_TENANT_ID")),
        Value.from(Value.Str("AZURE_CLIENT_ID")),
        Value.from(Value.Str("AZURE_CLIENT_SECRET")),
        Value.from(Value.Str("AZURE_CLIENT_CERTIFICATE_PATH")),
        Value.from(Value.Str("AZURE_CLIENT_CERTIFICATE_PASSWORD")),
        Value.from(Value.Str("AZURE_USERNAME")),
        Value.from(Value.Str("AZURE_PASSWORD")),
        Value.from(Value.Str("AZURE_ADDITIONALLY_ALLOWED_TENANTS")),
        Value.from(Value.Str("AZURE_CLIENT_SEND_CERTIFICATE_CHAIN")),
    ))

public fun getAdditionallyAllowedTenants(): Value {
    val additionallyAllowedValues: Value = getValue(process.env, Value.Str("AZURE_ADDITIONALLY_ALLOWED_TENANTS"))
    return (if (isTrue(additionallyAllowedValues)) {
        split(additionallyAllowedValues, Value.Str(";"))
    } else {
        Value.Null
    })
}

public val CREDENTIAL_NAME: Value = Value.Str("EnvironmentCredential")

public val LOGGER: Value = credentialLogger(CREDENTIAL_NAME, Value.Null)

public fun getSendCertificateChain(): Value {
    val sendCertificateChain: Value = toLowerCase((coalesce(getValue(process.env, Value.Str("AZURE_CLIENT_SEND_CERTIFICATE_CHAIN")), Value.Str(""))))
    var result: Value = run {
        val orL = Value.from(isEqual(sendCertificateChain, Value.Str("true")))
        if (isTrue(orL)) {
            orL
        } else {
            Value.from(isEqual(sendCertificateChain, Value.Str("1")))
        }
    }
    LOGGER.verbose(Value.strFrom(RustAllocString.from("AZURE_CLIENT_SEND_CERTIFICATE_CHAIN: " + (getValue(process.env, Value.Str("AZURE_CLIENT_SEND_CERTIFICATE_CHAIN"))) + "; sendCertificateChain: " + result)))
    return result
}

public open class EnvironmentCredential(
    public var credential: Value,
) {
    public open fun clone(): EnvironmentCredential = EnvironmentCredential(credential)

    override fun toString(): String = "EnvironmentCredential(credential=$credential)"

    public open fun constructor(ctorArgs: List<Value>) {
        val options: Value = getArg(ctorArgs, 0, Value.Null)
        // Keep track of any missing environment variables for error details
        val assigned: Value = join(getValue(processEnvVars(ALL_SUPPORTED_ENVIRONMENT_VARIABLES), Value.Str("assigned")), Value.Str(", "))
        LOGGER.info(Value.strFrom(RustAllocString.from("Found the following environment variables: $assigned")))
        val tenantId: Value = getValue(process.env, Value.Str("AZURE_TENANT_ID"))
        val clientId: Value = getValue(process.env, Value.Str("AZURE_CLIENT_ID"))
        val clientSecret: Value = getValue(process.env, Value.Str("AZURE_CLIENT_SECRET"))
        val additionallyAllowedTenants: Value = coalesce(getValue(options, Value.Str("additionallyAllowedTenants")), getAdditionallyAllowedTenants())
        val sendCertificateChain: Value = getSendCertificateChain()
        var newOptions: Value = run {
            val m77 = Value.mapNew()
            mergeObject(m77, (options))
            setValue(m77, Value.Str("additionallyAllowedTenants"), Value.from(additionallyAllowedTenants.clone()))
            setValue(m77, Value.Str("sendCertificateChain"), Value.from(sendCertificateChain.clone()))
            m77
        }
        if (isTrue(tenantId)) {
            checkTenantId(LOGGER, tenantId)
        }
        if (isTrue(tenantId) && isTrue(clientId) && isTrue(clientSecret)) {
            LOGGER.info(Value.strFrom(RustAllocString.from("Invoking ClientSecretCredential with tenant ID: $tenantId, clientId: $clientId and clientSecret: [REDACTED]")))
            this.credential = Value.from(ClientSecretCredential.new(listOf(Value.from(tenantId), Value.from(clientId), Value.from(clientSecret), Value.from(newOptions))))
            return
        }
        val certificatePath: Value = getValue(process.env, Value.Str("AZURE_CLIENT_CERTIFICATE_PATH"))
        val certificatePassword: Value = getValue(process.env, Value.Str("AZURE_CLIENT_CERTIFICATE_PASSWORD"))
        if (isTrue(tenantId) && isTrue(clientId) && isTrue(certificatePath)) {
            LOGGER.info(Value.strFrom(RustAllocString.from("Invoking ClientCertificateCredential with tenant ID: $tenantId, clientId: $clientId and certificatePath: $certificatePath")))
            this.credential = Value.from(ClientCertificateCredential.new(listOf(Value.from(tenantId), Value.from(clientId), Value.from(run {
                val m78 = Value.mapNew()
                setValue(m78, Value.Str("certificatePath"), Value.from(certificatePath.clone()))
                setValue(m78, Value.Str("certificatePassword"), Value.from(certificatePassword.clone()))
                m78
            }), Value.from(newOptions))))
            return
        }
        val username: Value = getValue(process.env, Value.Str("AZURE_USERNAME"))
        val password: Value = getValue(process.env, Value.Str("AZURE_PASSWORD"))
        if (isTrue(tenantId) && isTrue(clientId) && isTrue(username) && isTrue(password)) {
            LOGGER.info(Value.strFrom(RustAllocString.from("Invoking UsernamePasswordCredential with tenant ID: $tenantId, clientId: $clientId and username: $username")))
            LOGGER.warning(Value.Str("Environment is configured to use username and password authentication. This authentication method is deprecated, as it doesn't support multifactor authentication (MFA). Use a more secure credential. For more details, see https://aka.ms/azsdk/identity/mfa."))
            this.credential = Value.from(UsernamePasswordCredential.new(listOf(Value.from(tenantId), Value.from(clientId), Value.from(username), Value.from(password), Value.from(newOptions))))
        }
    }

    /**
     * * Authenticates with Microsoft Entra ID and returns an access token if successful.
     * *
     * * @param scopes - The list of scopes for which the token will have access.
     * * @param options - Optional parameters. See (@link GetTokenOptions).
     */
    public open fun getToken(scopes: Value, options: Value): Value {
        var options1 = options
        if (isNull(options1)) {
            options1 = Value.from(Value.mapNew())
        }
        return invokeMethod((TRACING_CLIENT), "withSpan", listOf(Value.from(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME.getToken"))), Value.from(options1), Value.from(Value.from(closure@{ newOptions: Value ->
            if (isTrue(this.credential)) {
                var tryRet15: Value = Value.Null
                var tryDidRet15: Boolean = false
                val tryResult =
                    tsTry(closure1@{
                        var result: Value = invokeMethod((this.credential), "getToken", listOf(Value.from(scopes), Value.from(newOptions)))
                        getValue(LOGGER, Value.Str("getToken")).info(formatSuccess(scopes))
                        tryRet15 = Value.from(result)
                        tryDidRet15 = true
                        return@closure1 Value.Null
                    })
                if (tryResult != null) {
                    val tryErr = tryResult
                    val err: Value = tryErr.clone()
                    var authenticationError =
                        Value.from(AuthenticationError.new(listOf(Value.from(Value.Int(400L)), Value.from(run {
                            val m79 = Value.mapNew()
                            setValue(m79, Value.Str("error"), Value.from(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME authentication failed. To troubleshoot, visit https://aka.ms/azsdk/js/identity/environmentcredential/troubleshoot."))))
                            setValue(m79, Value.Str("error_description"), Value.from(join(split(Value.strFrom(RustAllocString.from((getValue(err, Value.Str("message"))).toString())), Value.Str("More details:")), Value.Str(""))))
                            m79
                        }))))
                    getValue(LOGGER, Value.Str("getToken")).info(formatError(scopes, authenticationError))
                    jsThrow(authenticationError)
                }
                if (tryDidRet15) {
                    return@closure tryRet15
                }
            }
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME is unavailable. No underlying credential could be used. To troubleshoot, visit https://aka.ms/azsdk/js/identity/environmentcredential/troubleshoot.")))))))
        }))))
    }

    public companion object {
        public fun newInstance(args: List<Value>): EnvironmentCredential {
            val instance = EnvironmentCredential(credential = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = EnvironmentCredential.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "getToken" -> Value.from(instance.getToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "_credential" -> instance.credential.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "_credential" -> {
                            instance.credential = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}
