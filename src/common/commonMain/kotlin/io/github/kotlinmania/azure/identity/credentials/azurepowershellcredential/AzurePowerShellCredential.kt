// port-lint: source credentials/azurePowerShellCredential.rs
package io.github.kotlinmania.azure.identity.credentials.azurepowershellcredential

import io.github.kotlinmania.azure.identity.errors.CredentialUnavailableError
import io.github.kotlinmania.azure.identity.util.logging.credentialLogger
import io.github.kotlinmania.azure.identity.util.logging.formatError
import io.github.kotlinmania.azure.identity.util.logging.formatSuccess
import io.github.kotlinmania.azure.identity.util.processmultitenantrequest.processMultiTenantRequest
import io.github.kotlinmania.azure.identity.util.processutils.PROCESS_UTILS
import io.github.kotlinmania.azure.identity.util.scopeutils.ensureValidScopeForDevTimeCreds
import io.github.kotlinmania.azure.identity.util.scopeutils.getScopeResource
import io.github.kotlinmania.azure.identity.util.tenantidutils.checkTenantId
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

public val LOGGER: Value = credentialLogger(Value.Str("AzurePowerShellCredential"), Value.Null)

public val IS_WINDOWS: Value = Value.from(isEqual(process.platform, Value.Str("win32")))

public val POWER_SHELL_RESOURCE_ENVIRONMENT_VARIABLE: Value = Value.Str("AZURE_IDENTITY_POWERSHELL_RESOURCE")

public val POWER_SHELL_TENANT_ENVIRONMENT_VARIABLE: Value = Value.Str("AZURE_IDENTITY_POWERSHELL_TENANT_ID")

public val POWER_SHELL_PRIVATE_ENVIRONMENT_VARIABLES: Value = Value.setNew()

/**
 * * Creates the child environment used to pass private values to PowerShell.
 * *
 * * @param resource - The resource passed to PowerShell.
 * * @param tenantId - The optional tenant ID passed to PowerShell.
 * * @param environment - The environment to copy.
 * * @returns A child environment containing canonical private variable names.
 * * @internal
 */
public fun createPowerShellEnvironment(resource: Value, tenantId: Value, environment: Value): Value {
    var environment1 = environment
    if (isNull(environment1)) {
        environment1 = Value.from(process.env)
    }
    var childEnvironment: Value =
        Object.fromEntries(
            Object.entries(environment1).filter({ p0: Value ->
                var name: Value = getValue(p0, Value.Int(0L))
                !isTrue(POWER_SHELL_PRIVATE_ENVIRONMENT_VARIABLES.has(toLowerCase(name)))
            }),
        )
    addElementToObject(childEnvironment, POWER_SHELL_RESOURCE_ENVIRONMENT_VARIABLE, resource.clone())
    addElementToObject(childEnvironment, POWER_SHELL_TENANT_ENVIRONMENT_VARIABLE, coalesce(tenantId, Value.Str("")))
    return childEnvironment
}

/**
 * * Returns a platform-appropriate command name by appending ".exe" on Windows.
 * *
 * * @internal
 */
public fun formatCommand(commandName: Value): Value {
    if (isTrue(IS_WINDOWS)) {
        return Value.strFrom(RustAllocString.from("$commandName.exe"))
    } else {
        return commandName
    }
    return Value.Null
}

/**
 * * Receives a list of commands to run, executes them, then returns the outputs.
 * * If anything fails, an error is thrown.
 * * @internal
 */
public fun runCommands(commands: Value, timeout: Value, env: Value): Value {
    val results: Value = Value.arrayNew()
    for (command in iterValues((commands))) {
        val fileparametersVariable = command
        val file: Value = getValue(fileparametersVariable, Value.Int(0L))
        val parameters: Value = getValue(fileparametersVariable, Value.Int(1L))
        var result: Value =
            invokeMethod((PROCESS_UTILS), "execFile", listOf(Value.from(file), Value.from(parameters), Value.from(run {
                val m41 = Value.mapNew()
                setValue(m41, Value.Str("encoding"), Value.from(Value.Str("utf8")))
                setValue(m41, Value.Str("env"), Value.from(env.clone()))
                setValue(m41, Value.Str("timeout"), Value.from(timeout.clone()))
                m41
            })))
        results.push(result.clone())
    }
    return Value.from(results)
}

/**
 * * Known PowerShell errors
 * * @internal
 */
public val POWER_SHELL_ERRORS: Value =
    run {
        val m42 = Value.mapNew()
        setValue(m42, Value.Str("login"), Value.from(Value.Str("Run Connect-AzAccount to login")))
        setValue(m42, Value.Str("installed"), Value.from(Value.Str("The specified module 'Az.Accounts' with version '2.2.0' was not loaded because no valid module file was found in any module directory")))
        m42
    }

/**
 * * Messages to use when throwing in this credential.
 * * @internal
 */
public val POWER_SHELL_PUBLIC_ERROR_MESSAGES: Value =
    run {
        val m43 = Value.mapNew()
        setValue(m43, Value.Str("login"), Value.from(Value.Str("Please run 'Connect-AzAccount' from PowerShell to authenticate before using this credential.")))
        setValue(m43, Value.Str("installed"), Value.from(Value.Str("The 'Az.Account' module >= 2.2.0 is not installed. Install the Azure Az PowerShell module with: \"Install-Module -Name Az -Scope CurrentUser -Repository PSGallery -Force\".")))
        setValue(m43, Value.Str("claim"), Value.from(Value.Str("This credential doesn't support claims challenges. To authenticate with the required claims, please run the following command:")))
        setValue(m43, Value.Str("troubleshoot"), Value.from(Value.Str("To troubleshoot, visit https://aka.ms/azsdk/js/identity/powershellcredential/troubleshoot.")))
        m43
    }

// PowerShell Azure User not logged in error check.
public fun isLoginError(err: Value): Value = Value.from(getValue(err, Value.Str("message")).match(Value.strFrom(RustAllocString.from("(.*)" + (getValue(POWER_SHELL_ERRORS, Value.Str("login"))) + "(.*)"))))

// Az Module not Installed in Azure PowerShell check.
public fun isNotInstalledError(err: Value): Value = Value.from(getValue(err, Value.Str("message")).match(getValue(POWER_SHELL_ERRORS, Value.Str("installed"))))

/**
 * * The PowerShell commands to be tried, in order.
 * *
 * * @internal
 */
public val COMMAND_STACK: Value = Value.arrayFrom(listOf(Value.from(formatCommand(Value.Str("pwsh")))))

public fun moduleInit4409() {
    if (isTrue(IS_WINDOWS)) {
        appendToArray(COMMAND_STACK, formatCommand(Value.Str("powershell")))
    }
}

public open class AzurePowerShellCredential(
    public var tenantId: Value,
    public var additionallyAllowedTenantIds: Value,
    public var timeout: Value,
    internal var constructor: Value,
) {
    public open fun clone(): AzurePowerShellCredential = AzurePowerShellCredential(tenantId, additionallyAllowedTenantIds, timeout, constructor)

    override fun toString(): String = "AzurePowerShellCredential(tenantId=$tenantId, additionallyAllowedTenantIds=$additionallyAllowedTenantIds, timeout=$timeout, constructor=$constructor)"

    public open fun constructor(ctorArgs: List<Value>) {
        val options: Value = getArg(ctorArgs, 0, Value.Null)
        if (isTrue(getValue(options, Value.Str("tenantId")))) {
            checkTenantId(LOGGER, getValue(options, Value.Str("tenantId")))
            this.tenantId = getValue(options, Value.Str("tenantId"))
        }
        this.additionallyAllowedTenantIds = resolveAdditionallyAllowedTenantIds(getValue(options, Value.Str("additionallyAllowedTenants")))
        this.timeout = getValue(options, Value.Str("processTimeoutInMs"))
    }

    /**
     * * Gets the access token from Azure PowerShell
     * * @param resource - The resource to use when getting the token
     */
    public open fun getAzurePowerShellAccessToken(resource: Value, tenantId: Value, timeout: Value): Value {
        for (powerShellCommand in iterValues((Value.arrayFrom(listOf(Value.from(COMMAND_STACK)))))) {
            val tryResult =
                tsTry({
                    runCommands(Value.arrayFrom(listOf(Value.from(Value.arrayFrom(listOf(Value.from(powerShellCommand), Value.from(Value.Str("/?"))))))), timeout, Value.Null)
                })
            if (tryResult != null) {
                // Remove this credential from the original stack so that we don't try it again.
                shift(COMMAND_STACK.clone())
                continue
            }
            var results: Value =
                runCommands(Value.arrayFrom(listOf(Value.from(Value.arrayFrom(listOf(
                    Value.from(powerShellCommand),
                    Value.from(Value.Str("-NoProfile")),
                    Value.from(Value.Str("-NonInteractive")),
                    Value.from(Value.Str("-Command")),
                    Value.from(Value.strFrom(RustAllocString.from("\n          \$tenantId = \$env:$POWER_SHELL_TENANT_ENVIRONMENT_VARIABLE\n          \$resource = \$env:$POWER_SHELL_RESOURCE_ENVIRONMENT_VARIABLE\n          \$m = Import-Module Az.Accounts -MinimumVersion 2.2.0 -PassThru\n          \$useSecureString = \$m.Version -ge [version]'2.17.0' -and \$m.Version -lt [version]'5.0.0'\n\n          \$params = @{\n            ResourceUrl = \$resource\n          }\n\n          if (\$tenantId.Length -gt 0) {\n            \$params[\"TenantId\"] = \$tenantId\n          }\n\n          if (\$useSecureString) {\n            \$params[\"AsSecureString\"] = \$true\n          }\n\n          \$token = Get-AzAccessToken @params\n\n          \$result = New-Object -TypeName PSObject\n          \$result | Add-Member -MemberType NoteProperty -Name ExpiresOn -Value \$token.ExpiresOn\n\n          if (\$token.Token -is [System.Security.SecureString]) {\n            if (\$PSVersionTable.PSVersion.Major -lt 7) {\n              \$ssPtr = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR(\$token.Token)\n              try {\n                \$result | Add-Member -MemberType NoteProperty -Name Token -Value ([System.Runtime.InteropServices.Marshal]::PtrToStringBSTR(\$ssPtr))\n              }\n              finally {\n                [System.Runtime.InteropServices.Marshal]::ZeroFreeBSTR(\$ssPtr)\n              }\n            }\n            else {\n              \$result | Add-Member -MemberType NoteProperty -Name Token -Value (\$token.Token | ConvertFrom-SecureString -AsPlainText)\n            }\n          }\n          else {\n            \$result | Add-Member -MemberType NoteProperty -Name Token -Value \$token.Token\n          }\n\n          Write-Output (ConvertTo-Json \$result)\n          "))),
                ))))), timeout, createPowerShellEnvironment(resource, tenantId, Value.Null))
            var result: Value =
                ((results
                    .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)
            return parseJsonToken(result)
        }
        jsThrow(Value.Str("Unable to execute PowerShell. Ensure that it is installed in your system"))
    }

    /**
     * * Authenticates with Microsoft Entra ID and returns an access token if successful.
     * * If the authentication cannot be performed through PowerShell, a (@link CredentialUnavailableError) will be thrown.
     * *
     * * @param scopes - The list of scopes for which the token will have access.
     * * @param options - The options used to configure any requests this TokenCredential implementation might make.
     */
    public open fun getToken(scopes: Value, options: Value): Value {
        var options1 = options
        if (isNull(options1)) {
            options1 = Value.from(Value.mapNew())
        }
        return Value.from(invokeMethod((TRACING_CLIENT), "withSpan", listOf(Value.from(Value.strFrom(RustAllocString.from((getValue(this.constructor, Value.Str("name"))).toString() + ".getToken"))), Value.from(options1), Value.from(Value.from(closure@{
            var scope: Value =
                (if (
                    when (scopes) {
                        is Value.Str -> true
                        else -> false
                    }
                ) {
                    scopes.clone()
                } else {
                    ((scopes
                        .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)
                })
            var claimsValue: Value = getValue(options1, Value.Str("claims"))
            if (isTrue(claimsValue) && isTrue(trim(claimsValue))) {
                val encodedClaims: Value = uint8ArrayToString(stringToUint8Array(claimsValue, Value.Str("utf-8")), Value.Str("base64"))
                var loginCmd: Value = Value.strFrom(RustAllocString.from("Connect-AzAccount -ClaimsChallenge $encodedClaims"))
                val tenantIdFromOptions: Value = getValue(options1, Value.Str("tenantId"))
                if (isTrue(tenantIdFromOptions)) {
                    loginCmd = add(loginCmd, Value.strFrom(RustAllocString.from(" -Tenant $tenantIdFromOptions")))
                }
                val error = Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((getValue(POWER_SHELL_PUBLIC_ERROR_MESSAGES, Value.Str("claim"))).toString() + " " + loginCmd))))))
                getValue(LOGGER, Value.Str("getToken")).info(formatError(scope, error))
                jsThrow(error)
            }
            var tenantId: Value = processMultiTenantRequest(this.tenantId, options1, this.additionallyAllowedTenantIds, Value.Null)
            if (isTrue(tenantId)) {
                checkTenantId(LOGGER, tenantId)
            }
            var tryRet8: Value = Value.Null
            var tryDidRet8: Boolean = false
            val tryResult =
                tsTry(closure1@{
                    ensureValidScopeForDevTimeCreds(scope, LOGGER)
                    getValue(LOGGER, Value.Str("getToken")).info(Value.strFrom(RustAllocString.from("Using the scope $scope")))
                    var resource: Value = getScopeResource(scope)
                    var response: Value = this.getAzurePowerShellAccessToken(resource, tenantId, this.timeout)
                    getValue(LOGGER, Value.Str("getToken")).info(formatSuccess(scopes))
                    tryRet8 = Value.from(run {
                        val m44 = Value.mapNew()
                        setValue(m44, Value.Str("token"), Value.from(getValue(response, Value.Str("Token"))))
                        setValue(m44, Value.Str("expiresOnTimestamp"), Value.from(Value.dateNew(listOf(Value.from(getValue(response, Value.Str("ExpiresOn"))))).getTime()))
                        setValue(m44, Value.Str("tokenType"), Value.from(Value.Str("Bearer")))
                        m44
                    })
                    tryDidRet8 = true
                    return@closure1 Value.Null
                })
            if (tryResult != null) {
                val tryErr = tryResult
                val err: Value = tryErr.clone()
                if (isTrue(isNotInstalledError(err))) {
                    val error1 = Value.from(CredentialUnavailableError.new(listOf(Value.from(getValue(POWER_SHELL_PUBLIC_ERROR_MESSAGES, Value.Str("installed"))))))
                    getValue(LOGGER, Value.Str("getToken")).info(formatError(scope, error1))
                    jsThrow(error1)
                } else if (isTrue(isLoginError(err))) {
                    val error2 = Value.from(CredentialUnavailableError.new(listOf(Value.from(getValue(POWER_SHELL_PUBLIC_ERROR_MESSAGES, Value.Str("login"))))))
                    getValue(LOGGER, Value.Str("getToken")).info(formatError(scope, error2))
                    jsThrow(error2)
                }
                val error3 = Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((err).toString() + ". " + (getValue(POWER_SHELL_PUBLIC_ERROR_MESSAGES, Value.Str("troubleshoot")))))))))
                getValue(LOGGER, Value.Str("getToken")).info(formatError(scope, error3))
                jsThrow(error3)
            }
            if (tryDidRet8) {
                return@closure tryRet8
            }
        })))))
    }

    public companion object {
        public fun newInstance(args: List<Value>): AzurePowerShellCredential {
            val instance = AzurePowerShellCredential(tenantId = Value.Null, additionallyAllowedTenantIds = Value.Null, timeout = Value.Null, constructor = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = AzurePowerShellCredential.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "getAzurePowerShellAccessToken" -> Value.from(instance.getAzurePowerShellAccessToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L))))
                        "getToken" -> Value.from(instance.getToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "tenantId" -> instance.tenantId.clone()
                        "additionallyAllowedTenantIds" -> instance.additionallyAllowedTenantIds.clone()
                        "timeout" -> instance.timeout.clone()
                        "constructor" -> instance.constructor.clone()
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
                        "timeout" -> {
                            instance.timeout = v
                        }
                        "constructor" -> {
                            instance.constructor = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}

/**
 * *
 * * @internal
 */
public fun parseJsonToken(result: Value): Value {
    val jsonRegex: Value = Value.Str("/{[^{}]*}/g")
    val matches: Value = result.match(jsonRegex)
    var resultWithoutToken: Value = result.clone()
    if (isTrue(matches)) {
        var tryRet9: Value = Value.Null
        var tryDidRet9: Boolean = false
        val tryResult =
            tsTry(closure2@{
                for (item in iterValues((matches))) {
                    var tryRet10: Value = Value.Null
                    var tryDidRet10: Boolean = false
                    val tryResult =
                        tsTry(closure3@{
                            var jsonContent: Value = jsonParse(item)
                            if (isTrue(getValue(jsonContent, Value.Str("Token")))) {
                                resultWithoutToken = replaceStr(resultWithoutToken, item, Value.Str(""))
                                if (isTrue(resultWithoutToken)) {
                                    getValue(LOGGER, Value.Str("getToken")).warning(resultWithoutToken)
                                }
                                tryRet10 = Value.from(jsonContent)
                                tryDidRet10 = true
                                return@closure3 Value.Null
                            }
                        })
                    if (tryResult != null) {
                        continue
                    }
                    if (tryDidRet10) {
                        run {
                            tryRet9 = tryRet10
                            tryDidRet9 = true
                            return@closure2 Value.Null
                        }
                    }
                }
            })
        if (tryResult != null) {
            val tryErr = tryResult
            val e: Value = tryErr.clone()
            jsThrow(Value.strFrom(RustAllocString.from("Unable to parse the output of PowerShell. Received output: $result")), run {
                val m451 = Value.mapNew()
                setValue(m451, Value.Str("cause"), Value.from(e.clone()))
                m451
            })
        }
        if (tryDidRet9) {
            return tryRet9
        }
    }
    jsThrow(Value.strFrom(RustAllocString.from("No access token found in the output. Received output: $result")))
}
