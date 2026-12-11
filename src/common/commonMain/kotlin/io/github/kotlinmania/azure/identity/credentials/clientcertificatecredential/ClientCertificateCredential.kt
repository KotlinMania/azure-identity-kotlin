// port-lint: source credentials/clientCertificateCredential.rs
package io.github.kotlinmania.azure.identity.credentials.clientcertificatecredential

import io.github.kotlinmania.azure.identity.msal.nodeflows.msalclient.createMsalClient
import io.github.kotlinmania.azure.identity.util.certificatesutils.extractPemCertificateKeys
import io.github.kotlinmania.azure.identity.util.logging.credentialLogger
import io.github.kotlinmania.azure.identity.util.processmultitenantrequest.processMultiTenantRequest
import io.github.kotlinmania.azure.identity.util.tenantidutils.resolveAdditionallyAllowedTenantIds
import io.github.kotlinmania.azure.identity.util.tracing.TRACING_CLIENT
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.slice.asArray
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

public val CREDENTIAL_NAME: Value = Value.Str("ClientCertificateCredential")

public val LOGGER: Value = credentialLogger(CREDENTIAL_NAME, Value.Null)

public open class ClientCertificateCredential(
    public var tenantId: Value,
    public var additionallyAllowedTenantIds: Value,
    public var certificateConfiguration: Value,
    public var sendCertificateChain: Value,
    public var msalClient: Value,
) {
    public open fun clone(): ClientCertificateCredential = ClientCertificateCredential(tenantId, additionallyAllowedTenantIds, certificateConfiguration, sendCertificateChain, msalClient)

    override fun toString(): String = "ClientCertificateCredential(tenantId=$tenantId, additionallyAllowedTenantIds=$additionallyAllowedTenantIds, certificateConfiguration=$certificateConfiguration, sendCertificateChain=$sendCertificateChain, msalClient=$msalClient)"

    public open fun constructor(ctorArgs: List<Value>) {
        val tenantId: Value = getArg(ctorArgs, 0, Value.Null)
        val clientId: Value = getArg(ctorArgs, 1, Value.Null)
        val certificatePathOrConfiguration: Value = getArg(ctorArgs, 2, Value.Null)
        val options: Value = getArg(ctorArgs, 3, Value.mapNew())
        if (!isTrue(tenantId) || !isTrue(clientId)) {
            jsThrow(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: tenantId and clientId are required parameters.")))
        }
        this.tenantId = tenantId
        this.additionallyAllowedTenantIds = resolveAdditionallyAllowedTenantIds(getValue(options, Value.Str("additionallyAllowedTenants")))
        this.sendCertificateChain = getValue(options, Value.Str("sendCertificateChain"))
        this.certificateConfiguration = run {
            val m53 = Value.mapNew()
            mergeObject(m53, (((if (
                when (certificatePathOrConfiguration) {
                    is Value.Str -> true
                    else -> false
                }
            ) {
                run {
                    val m541 = Value.mapNew()
                    setValue(m541, Value.Str("certificatePath"), Value.from(certificatePathOrConfiguration.clone()))
                    m541
                }
            } else {
                certificatePathOrConfiguration.clone()
            }))))
            m53
        }
        val certificate: Value = getValue(this.certificateConfiguration, Value.Str("certificate"))
        val certificatePath: Value = getValue(this.certificateConfiguration, Value.Str("certificatePath"))
        if (!isTrue(this.certificateConfiguration) || !isTrue((isTrue(certificate) || isTrue(certificatePath)))) {
            jsThrow(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: Provide either a PEM certificate in string form, or the path to that certificate in the filesystem. To troubleshoot, visit https://aka.ms/azsdk/js/identity/serviceprincipalauthentication/troubleshoot.")))
        }
        if (isTrue(certificate) && isTrue(certificatePath)) {
            jsThrow(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: To avoid unexpected behaviors, providing both the contents of a PEM certificate and the path to a PEM certificate is forbidden. To troubleshoot, visit https://aka.ms/azsdk/js/identity/serviceprincipalauthentication/troubleshoot.")))
        }
        this.msalClient = createMsalClient(clientId, tenantId, run {
            val m55 = Value.mapNew()
            mergeObject(m55, (options))
            setValue(m55, Value.Str("logger"), Value.from(LOGGER.clone()))
            m55
        })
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
        var options1 = options
        if (isNull(options1)) {
            options1 = Value.from(Value.mapNew())
        }
        return invokeMethod((TRACING_CLIENT), "withSpan", listOf(Value.from(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME.getToken"))), Value.from(options1), Value.from(Value.from(closure@{ newOptions: Value ->
            setValue(newOptions, Value.Str("tenantId"), processMultiTenantRequest(this.tenantId, newOptions, this.additionallyAllowedTenantIds, LOGGER))
            var arrayScopes: Value =
                (if (
                    when (scopes) {
                        is Value.Array -> true
                        else -> false
                    }
                ) {
                    scopes.clone()
                } else {
                    Value.arrayFrom(listOf(Value.from(scopes)))
                })
            var certificate: Value = this.buildClientCertificate()
            return@closure invokeMethod((this.msalClient), "getTokenByClientCertificate", listOf(Value.from(arrayScopes), Value.from(certificate), Value.from(newOptions)))
        }))))
    }

    public open fun buildClientCertificate(): Value {
        val parts: Value = parseCertificate(this.certificateConfiguration, coalesce(this.sendCertificateChain, Value.Bool(false)))
        var privateKey: Value = Value.Null
        if ((getValue(this.certificateConfiguration, Value.Str("certificatePassword")) != Value.Null)) {
            privateKey = Value.strFrom(RustAllocString.from((invokeMethod((createPrivateKey(run {
                val m60 = Value.mapNew()
                setValue(m60, Value.Str("key"), Value.from(getValue(parts, Value.Str("certificateContents"))))
                setValue(m60, Value.Str("passphrase"), Value.from(getValue(this.certificateConfiguration, Value.Str("certificatePassword"))))
                setValue(m60, Value.Str("format"), Value.from(Value.Str("pem")))
                m60
            })), "export", listOf(Value.from(run {
                val m61 = Value.mapNew()
                setValue(m61, Value.Str("format"), Value.from(Value.Str("pem")))
                setValue(m61, Value.Str("type"), Value.from(Value.Str("pkcs8")))
                m61
            })))).toString()))
        } else {
            privateKey = getValue(parts, Value.Str("certificateContents"))
        }
        return run {
            val m62 = Value.mapNew()
            setValue(m62, Value.Str("thumbprint"), Value.from(getValue(parts, Value.Str("thumbprint"))))
            setValue(m62, Value.Str("thumbprintSha256"), Value.from(getValue(parts, Value.Str("thumbprintSha256"))))
            setValue(m62, Value.Str("privateKey"), Value.from(privateKey.clone()))
            setValue(m62, Value.Str("x5c"), Value.from(getValue(parts, Value.Str("x5c"))))
            m62
        }
    }

    public companion object {
        public fun newInstance(args: List<Value>): ClientCertificateCredential {
            val instance = ClientCertificateCredential(tenantId = Value.Null, additionallyAllowedTenantIds = Value.Null, certificateConfiguration = Value.Null, sendCertificateChain = Value.Null, msalClient = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = ClientCertificateCredential.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "getToken" -> Value.from(instance.getToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "buildClientCertificate" -> Value.from(instance.buildClientCertificate())
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "tenantId" -> instance.tenantId.clone()
                        "additionallyAllowedTenantIds" -> instance.additionallyAllowedTenantIds.clone()
                        "certificateConfiguration" -> instance.certificateConfiguration.clone()
                        "sendCertificateChain" -> instance.sendCertificateChain.clone()
                        "msalClient" -> instance.msalClient.clone()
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
                        "certificateConfiguration" -> {
                            instance.certificateConfiguration = v
                        }
                        "sendCertificateChain" -> {
                            instance.sendCertificateChain = v
                        }
                        "msalClient" -> {
                            instance.msalClient = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}

/**
 * * Parses a certificate into its relevant parts
 * *
 * * @param certificateConfiguration - The certificate contents or path to the certificate
 * * @param sendCertificateChain - true if the entire certificate chain should be sent for SNI, false otherwise
 * * @returns The parsed certificate parts and the certificate contents
 */
public fun parseCertificate(certificateConfiguration: Value, sendCertificateChain: Value): Value {
    val certificate: Value = getValue(certificateConfiguration, Value.Str("certificate"))
    val certificatePath: Value = getValue(certificateConfiguration, Value.Str("certificatePath"))
    var certificateContents: Value = run {
        val orL = Value.from(certificate)
        if (isTrue(orL)) {
            orL
        } else {
            Value.from((readFile(certificatePath, Value.Str("utf8"))))
        }
    }
    var x5c: Value =
        (if (sendCertificateChain.asBool() == true) {
            certificateContents.clone()
        } else {
            Value.Null
        })
    val publicKeys: Value = extractPemCertificateKeys(certificateContents)
    var thumbprint: Value =
        toUpperCase(invokeMethod((invokeMethod((createHash(Value.Str("sha1"))), "update", listOf(Value.from(Buffer.from(((publicKeys
            .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null), Value.Str("base64")))))), "digest", listOf(Value.from(Value.Str("hex")))))
    var thumbprintSha256: Value =
        toUpperCase(invokeMethod((invokeMethod((createHash(Value.Str("sha256"))), "update", listOf(Value.from(Buffer.from(((publicKeys
            .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null), Value.Str("base64")))))), "digest", listOf(Value.from(Value.Str("hex")))))
    return run {
        val m63 = Value.mapNew()
        setValue(m63, Value.Str("certificateContents"), Value.from(certificateContents.clone()))
        setValue(m63, Value.Str("thumbprintSha256"), Value.from(thumbprintSha256.clone()))
        setValue(m63, Value.Str("thumbprint"), Value.from(thumbprint.clone()))
        setValue(m63, Value.Str("x5c"), Value.from(x5c.clone()))
        m63
    }
}
