// port-lint: source credentials/onBehalfOfCredential.rs
package io.github.kotlinmania.azure.identity.credentials.onbehalfofcredential

import io.github.kotlinmania.azure.identity.errors.CredentialUnavailableError
import io.github.kotlinmania.azure.identity.msal.nodeflows.msalclient.createMsalClient
import io.github.kotlinmania.azure.identity.util.logging.credentialLogger
import io.github.kotlinmania.azure.identity.util.logging.formatError
import io.github.kotlinmania.azure.identity.util.processmultitenantrequest.processMultiTenantRequest
import io.github.kotlinmania.azure.identity.util.scopeutils.ensureScopes
import io.github.kotlinmania.azure.identity.util.tenantidutils.resolveAdditionallyAllowedTenantIds
import io.github.kotlinmania.azure.identity.util.tracing.TRACING_CLIENT
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.clone.clone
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

public val CREDENTIAL_NAME: Value = Value.Str("OnBehalfOfCredential")

public val LOGGER: Value = credentialLogger(CREDENTIAL_NAME, Value.Null)

public open class OnBehalfOfCredential(
    public var tenantId: Value,
    public var additionallyAllowedTenantIds: Value,
    public var msalClient: Value,
    public var sendCertificateChain: Value,
    public var certificatePath: Value,
    public var clientSecret: Value,
    public var userAssertionToken: Value,
    public var clientAssertion: Value,
) {
    public open fun clone(): OnBehalfOfCredential = OnBehalfOfCredential(tenantId, additionallyAllowedTenantIds, msalClient, sendCertificateChain, certificatePath, clientSecret, userAssertionToken, clientAssertion)

    override fun toString(): String = "OnBehalfOfCredential(tenantId=$tenantId, additionallyAllowedTenantIds=$additionallyAllowedTenantIds, msalClient=$msalClient, sendCertificateChain=$sendCertificateChain, certificatePath=$certificatePath, clientSecret=$clientSecret, userAssertionToken=$userAssertionToken, clientAssertion=$clientAssertion)"

    public open fun constructor(ctorArgs: List<Value>) {
        val options: Value = getArg(ctorArgs, 0, Value.Null)
        val objDestr142: Value = options
        val clientSecret: Value = getValue(objDestr142, Value.Str("clientSecret"))
        val objDestr143: Value = options
        val certificatePath: Value = getValue(objDestr143, Value.Str("certificatePath"))
        val sendCertificateChain: Value = getValue(objDestr143, Value.Str("sendCertificateChain"))
        val objDestr144: Value = options
        val getAssertion: Value = getValue(objDestr144, Value.Str("getAssertion"))
        val objDestr145: Value = options
        val tenantId: Value = getValue(objDestr145, Value.Str("tenantId"))
        val clientId: Value = getValue(objDestr145, Value.Str("clientId"))
        val userAssertionToken: Value = getValue(objDestr145, Value.Str("userAssertionToken"))
        val additionallyAllowedTenantIds: Value = getValue(objDestr145, Value.Str("additionallyAllowedTenants"))
        if (!isTrue(tenantId)) {
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: tenantId is a required parameter. To troubleshoot, visit https://aka.ms/azsdk/js/identity/serviceprincipalauthentication/troubleshoot.")))))))
        }
        if (!isTrue(clientId)) {
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: clientId is a required parameter. To troubleshoot, visit https://aka.ms/azsdk/js/identity/serviceprincipalauthentication/troubleshoot.")))))))
        }
        if (!isTrue(clientSecret) && !isTrue(certificatePath) && !isTrue(getAssertion)) {
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: You must provide one of clientSecret, certificatePath, or a getAssertion callback but none were provided. To troubleshoot, visit https://aka.ms/azsdk/js/identity/serviceprincipalauthentication/troubleshoot.")))))))
        }
        if (!isTrue(userAssertionToken)) {
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: userAssertionToken is a required parameter. To troubleshoot, visit https://aka.ms/azsdk/js/identity/serviceprincipalauthentication/troubleshoot.")))))))
        }
        this.certificatePath = certificatePath
        this.clientSecret = clientSecret
        this.userAssertionToken = userAssertionToken
        this.sendCertificateChain = sendCertificateChain
        this.clientAssertion = getAssertion
        this.tenantId = tenantId
        this.additionallyAllowedTenantIds = resolveAdditionallyAllowedTenantIds(additionallyAllowedTenantIds)
        this.msalClient = createMsalClient(clientId, this.tenantId, run {
            val m146 = Value.mapNew()
            mergeObject(m146, (options))
            setValue(m146, Value.Str("logger"), Value.from(LOGGER.clone()))
            m146
        })
    }

    /**
     * * Authenticates with Microsoft Entra ID and returns an access token if successful.
     * * If authentication fails, a (@link CredentialUnavailableError) will be thrown with the details of the failure.
     * *
     * * @param scopes - The list of scopes for which the token will have access.
     * * @param options - The options used to configure the underlying network requests.
     */
    public open fun getToken(scopes: Value, options: Value): Value {
        var options1 = options
        if (isNull(options1)) {
            options1 = Value.from(Value.mapNew())
        }
        return invokeMethod((TRACING_CLIENT), "withSpan", listOf(Value.from(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME.getToken"))), Value.from(options1), Value.from(Value.from(closure@{ newOptions: Value ->
            setValue(newOptions, Value.Str("tenantId"), processMultiTenantRequest(this.tenantId, newOptions, this.additionallyAllowedTenantIds, LOGGER))
            var arrayScopes: Value = ensureScopes(scopes)
            if (isTrue(this.certificatePath)) {
                val clientCertificate: Value = this.buildClientCertificate(this.certificatePath)
                return@closure invokeMethod((this.msalClient), "getTokenOnBehalfOf", listOf(Value.from(arrayScopes), Value.from(this.userAssertionToken), Value.from(clientCertificate), Value.from(newOptions)))
            } else if (isTrue(this.clientSecret)) {
                return@closure invokeMethod((this.msalClient), "getTokenOnBehalfOf", listOf(Value.from(arrayScopes), Value.from(this.userAssertionToken), Value.from(this.clientSecret), Value.from(options1)))
            } else if (isTrue(this.clientAssertion)) {
                return@closure invokeMethod((this.msalClient), "getTokenOnBehalfOf", listOf(Value.from(arrayScopes), Value.from(this.userAssertionToken), Value.from(this.clientAssertion), Value.from(options1)))
            } else {
                jsThrow(Value.Str("Expected either clientSecret or certificatePath or clientAssertion to be defined."))
            }
        }))))
    }

    public open fun buildClientCertificate(certificatePath: Value): Value {
        var tryRet17: Value = Value.Null
        var tryDidRet17: Boolean = false
        val tryResult =
            tsTry(closure1@{
                var parts: Value =
                    this.parseCertificate(run {
                        val m147 = Value.mapNew()
                        setValue(m147, Value.Str("certificatePath"), Value.from(certificatePath.clone()))
                        m147
                    }, this.sendCertificateChain)
                tryRet17 = Value.from(run {
                    val m149 = Value.mapNew()
                    setValue(m149, Value.Str("thumbprint"), Value.from(getValue(parts, Value.Str("thumbprint"))))
                    setValue(m149, Value.Str("thumbprintSha256"), Value.from(getValue(parts, Value.Str("thumbprintSha256"))))
                    setValue(m149, Value.Str("privateKey"), Value.from(getValue(parts, Value.Str("certificateContents"))))
                    setValue(m149, Value.Str("x5c"), Value.from(getValue(parts, Value.Str("x5c"))))
                    m149
                })
                tryDidRet17 = true
                return@closure1 Value.Null
            })
        if (tryResult != null) {
            val tryErr = tryResult
            val error: Value = tryErr.clone()
            LOGGER.info(formatError(Value.Str(""), error))
            jsThrow(error)
        }
        if (tryDidRet17) {
            return tryRet17
        }
        return Value.Null
    }

    public open fun parseCertificate(configuration: Value, sendCertificateChain: Value): Value {
        val certificatePath: Value = getValue(configuration, Value.Str("certificatePath"))
        val certificateContents: Value = readFile(certificatePath, Value.Str("utf8"))
        var x5c: Value =
            (if (sendCertificateChain.asBool() == true) {
                certificateContents.clone()
            } else {
                Value.Null
            })
        Value.Str("/(-+BEGIN CERTIFICATE-+)(\\n\\r?|\\r\\n?)([A-Za-z0-9+/\\n\\r]+=*)(\\n\\r?|\\r\\n?)(-+END CERTIFICATE-+)/g")
        val publicKeys: Value = Value.arrayNew()
        // Match all possible certificates, in the order they are in the file. These will form the chain that is used for x5c
        if (isEqual(Value.Int(publicKeys.len().toLong()), Value.Int(0L))) {
            jsThrow(Value.Str("The file at the specified path does not contain a PEM-encoded certificate."))
        }
        val thumbprint: Value = toUpperCase(invokeMethod((invokeMethod((createHash(Value.Str("sha1"))), "update", listOf(Value.from(Buffer.from((publicKeys.get(0) ?: Value.Null), Value.Str("base64")))))), "digest", listOf(Value.from(Value.Str("hex")))))
        val thumbprintSha256: Value = toUpperCase(invokeMethod((invokeMethod((createHash(Value.Str("sha256"))), "update", listOf(Value.from(Buffer.from((publicKeys.get(0) ?: Value.Null), Value.Str("base64")))))), "digest", listOf(Value.from(Value.Str("hex")))))
        return run {
            val m150 = Value.mapNew()
            setValue(m150, Value.Str("certificateContents"), Value.from(certificateContents.clone()))
            setValue(m150, Value.Str("thumbprintSha256"), Value.from(thumbprintSha256.clone()))
            setValue(m150, Value.Str("thumbprint"), Value.from(thumbprint.clone()))
            setValue(m150, Value.Str("x5c"), Value.from(x5c.clone()))
            m150
        }
    }

    public companion object {
        public fun newInstance(args: List<Value>): OnBehalfOfCredential {
            val instance = OnBehalfOfCredential(tenantId = Value.Null, additionallyAllowedTenantIds = Value.Null, msalClient = Value.Null, sendCertificateChain = Value.Null, certificatePath = Value.Null, clientSecret = Value.Null, userAssertionToken = Value.Null, clientAssertion = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = OnBehalfOfCredential.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "getToken" -> Value.from(instance.getToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "buildClientCertificate" -> Value.from(instance.buildClientCertificate(getValue(a, Value.Int(0L))))
                        "parseCertificate" -> Value.from(instance.parseCertificate(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "tenantId" -> instance.tenantId.clone()
                        "additionallyAllowedTenantIds" -> instance.additionallyAllowedTenantIds.clone()
                        "msalClient" -> instance.msalClient.clone()
                        "sendCertificateChain" -> instance.sendCertificateChain.clone()
                        "certificatePath" -> instance.certificatePath.clone()
                        "clientSecret" -> instance.clientSecret.clone()
                        "userAssertionToken" -> instance.userAssertionToken.clone()
                        "clientAssertion" -> instance.clientAssertion.clone()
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
                        "sendCertificateChain" -> {
                            instance.sendCertificateChain = v
                        }
                        "certificatePath" -> {
                            instance.certificatePath = v
                        }
                        "clientSecret" -> {
                            instance.clientSecret = v
                        }
                        "userAssertionToken" -> {
                            instance.userAssertionToken = v
                        }
                        "clientAssertion" -> {
                            instance.clientAssertion = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}
