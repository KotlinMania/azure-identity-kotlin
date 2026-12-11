// port-lint: source credentials/defaultAzureCredentialFunctions.rs
package io.github.kotlinmania.azure.identity.credentials.defaultazurecredentialfunctions

import io.github.kotlinmania.azure.identity.credentials.azureclicredential.AzureCliCredential
import io.github.kotlinmania.azure.identity.credentials.azuredeveloperclicredential.AzureDeveloperCliCredential
import io.github.kotlinmania.azure.identity.credentials.azurepowershellcredential.AzurePowerShellCredential
import io.github.kotlinmania.azure.identity.credentials.brokercredential.BrokerCredential
import io.github.kotlinmania.azure.identity.credentials.environmentcredential.EnvironmentCredential
import io.github.kotlinmania.azure.identity.credentials.managedidentitycredential.index.ManagedIdentityCredential
import io.github.kotlinmania.azure.identity.credentials.visualstudiocodecredential.VisualStudioCodeCredential
import io.github.kotlinmania.azure.identity.credentials.workloadidentitycredential.WorkloadIdentityCredential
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
 * * Creates a (@link BrokerCredential) instance with the provided options.
 * * This credential uses the Windows Authentication Manager (WAM) broker for authentication.
 * * It will only attempt to authenticate silently using the default broker account
 * *
 * * @param options - Options for configuring the credential.
 * *
 * * @internal
 */
public fun createDefaultBrokerCredential(options: Value): Value {
    var options1 = options
    if (isNull(options1)) {
        options1 = Value.from(Value.mapNew())
    }
    return Value.from(BrokerCredential.new(listOf(Value.from(options1))))
}

/**
 * * Creates a (@link VisualStudioCodeCredential) from the provided options.
 * * @param options - Options to configure the credential.
 * *
 * * @internal
 */
public fun createDefaultVisualStudioCodeCredential(options: Value): Value {
    var options1 = options
    if (isNull(options1)) {
        options1 = Value.from(Value.mapNew())
    }
    return Value.from(VisualStudioCodeCredential.new(listOf(Value.from(options1))))
}

/**
 * * Creates a (@link ManagedIdentityCredential) from the provided options.
 * * @param options - Options to configure the credential.
 * *
 * * @internal
 */
public fun createDefaultManagedIdentityCredential(options: Value): Value {
    var options1 = options
    if (isNull(options1)) {
        options1 = Value.from(Value.mapNew())
    }
    setValue(options1, Value.Str("retryOptions"), coalesce(getValue(options1, Value.Str("retryOptions")), run {
        val m681 = Value.mapNew()
        setValue(m681, Value.Str("maxRetries"), Value.from(Value.Int(5L)))
        setValue(m681, Value.Str("retryDelayInMs"), Value.from(Value.Int(800L)))
        m681
    }))
    // ManagedIdentityCredential inside DAC chain should send a probe request by default.
    // This is different from standalone ManagedIdentityCredential behavior
    // or when AZURE_TOKEN_CREDENTIALS is set to only ManagedIdentityCredential.
    setValue(options1, Value.Str("sendProbeRequest"), coalesce(getValue(options1, Value.Str("sendProbeRequest")), Value.Bool(true)))
    val managedIdentityClientId: Value = coalesce(getValue(options1, Value.Str("managedIdentityClientId")), getValue(process.env, Value.Str("AZURE_CLIENT_ID")))
    val workloadIdentityClientId: Value = coalesce(getValue(options1, Value.Str("workloadIdentityClientId")), managedIdentityClientId)
    val managedResourceId: Value = getValue(options1, Value.Str("managedIdentityResourceId"))
    val workloadFile: Value = getValue(process.env, Value.Str("AZURE_FEDERATED_TOKEN_FILE"))
    val tenantId: Value = coalesce(getValue(options1, Value.Str("tenantId")), getValue(process.env, Value.Str("AZURE_TENANT_ID")))
    if (isTrue(managedResourceId)) {
        var managedIdentityResourceIdOptions: Value = run {
            val m69 = Value.mapNew()
            mergeObject(m69, (options1))
            setValue(m69, Value.Str("resourceId"), Value.from(managedResourceId.clone()))
            m69
        }
        return Value.from(ManagedIdentityCredential.new(listOf(Value.from(managedIdentityResourceIdOptions))))
    }
    if (isTrue(workloadFile) && isTrue(workloadIdentityClientId)) {
        var workloadIdentityCredentialOptions: Value = run {
            val m70 = Value.mapNew()
            mergeObject(m70, (options1))
            setValue(m70, Value.Str("tenantId"), Value.from(tenantId.clone()))
            m70
        }
        return Value.from(ManagedIdentityCredential.new(listOf(Value.from(workloadIdentityClientId), Value.from(workloadIdentityCredentialOptions))))
    }
    if (isTrue(managedIdentityClientId)) {
        var managedIdentityClientOptions: Value = run {
            val m71 = Value.mapNew()
            mergeObject(m71, (options1))
            setValue(m71, Value.Str("clientId"), Value.from(managedIdentityClientId.clone()))
            m71
        }
        return Value.from(ManagedIdentityCredential.new(listOf(Value.from(managedIdentityClientOptions))))
    }
    return Value.from(ManagedIdentityCredential.new(listOf(Value.from(options1))))
}

/**
 * * Creates a (@link WorkloadIdentityCredential) from the provided options.
 * * @param options - Options to configure the credential.
 * *
 * * @internal
 */
public fun createDefaultWorkloadIdentityCredential(options: Value): Value {
    val managedIdentityClientId: Value = coalesce(getValue(options, Value.Str("managedIdentityClientId")), getValue(process.env, Value.Str("AZURE_CLIENT_ID")))
    val workloadIdentityClientId: Value = coalesce(getValue(options, Value.Str("workloadIdentityClientId")), managedIdentityClientId)
    val workloadFile: Value = getValue(process.env, Value.Str("AZURE_FEDERATED_TOKEN_FILE"))
    val tenantId: Value = coalesce(getValue(options, Value.Str("tenantId")), getValue(process.env, Value.Str("AZURE_TENANT_ID")))
    if (isTrue(workloadFile) && isTrue(workloadIdentityClientId)) {
        var workloadIdentityCredentialOptions: Value = run {
            val m72 = Value.mapNew()
            mergeObject(m72, (options))
            setValue(m72, Value.Str("tenantId"), Value.from(tenantId.clone()))
            setValue(m72, Value.Str("clientId"), Value.from(workloadIdentityClientId.clone()))
            setValue(m72, Value.Str("tokenFilePath"), Value.from(workloadFile.clone()))
            m72
        }
        return Value.from(WorkloadIdentityCredential.new(listOf(Value.from(workloadIdentityCredentialOptions))))
    }
    if (isTrue(tenantId)) {
        var workloadIdentityClientTenantOptions: Value = run {
            val m73 = Value.mapNew()
            mergeObject(m73, (options))
            setValue(m73, Value.Str("tenantId"), Value.from(tenantId.clone()))
            m73
        }
        return Value.from(WorkloadIdentityCredential.new(listOf(Value.from(workloadIdentityClientTenantOptions))))
    }
    return Value.from(WorkloadIdentityCredential.new(listOf(Value.from(options))))
}

/**
 * * Creates a (@link AzureDeveloperCliCredential) from the provided options.
 * * @param options - Options to configure the credential.
 * *
 * * @internal
 */
public fun createDefaultAzureDeveloperCliCredential(options: Value): Value {
    var options1 = options
    if (isNull(options1)) {
        options1 = Value.from(Value.mapNew())
    }
    return Value.from(AzureDeveloperCliCredential.new(listOf(Value.from(options1))))
}

/**
 * * Creates a (@link AzureCliCredential) from the provided options.
 * * @param options - Options to configure the credential.
 * *
 * * @internal
 */
public fun createDefaultAzureCliCredential(options: Value): Value {
    var options1 = options
    if (isNull(options1)) {
        options1 = Value.from(Value.mapNew())
    }
    return Value.from(AzureCliCredential.new(listOf(Value.from(options1))))
}

/**
 * * Creates a (@link AzurePowerShellCredential) from the provided options.
 * * @param options - Options to configure the credential.
 * *
 * * @internal
 */
public fun createDefaultAzurePowershellCredential(options: Value): Value {
    var options1 = options
    if (isNull(options1)) {
        options1 = Value.from(Value.mapNew())
    }
    return Value.from(AzurePowerShellCredential.new(listOf(Value.from(options1))))
}

/**
 * * Creates an (@link EnvironmentCredential) from the provided options.
 * * @param options - Options to configure the credential.
 * *
 * * @internal
 */
public fun createDefaultEnvironmentCredential(options: Value): Value {
    var options1 = options
    if (isNull(options1)) {
        options1 = Value.from(Value.mapNew())
    }
    return Value.from(EnvironmentCredential.new(listOf(Value.from(options1))))
}
