package com.sp.accounts.controller;

import com.sp.accounts.constants.AccountConstant;
import com.sp.accounts.dto.AccountContactInfoDTO;
import com.sp.accounts.dto.CustomerDto;
import com.sp.accounts.dto.ErrorResponseDto;
import com.sp.accounts.dto.ResponseDto;
import com.sp.accounts.services.IAccountServices;
import io.github.resilience4j.retry.annotation.Retry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Validated
@Tag(
        name = "CRUD APIs for the SPY Bank",
        description = "CRUD APIs for the SPY Bank as like CREATE, GET, UPDATE, DELETE"
)
public class AccountController {

    private final IAccountServices accountServices;

    private final Environment environment;

    private final AccountContactInfoDTO accountContactInfoDTO;

    private final Logger logger = LoggerFactory.getLogger(AccountController.class);

    @Value("${build.version}")
    private String buildInfo;

    @Operation(
            summary = "Create Operation",
            description = "Create Account  in SPY Bank"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Account of customer created successfully"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal Server Error"
            )
    })
    @PostMapping("/create")
    public ResponseEntity<ResponseDto> CreateAccount(@Valid @RequestBody CustomerDto customerDto) {
        logger.info("Create Account with mobile number: {}", customerDto.mobileNumber());
        accountServices.createAccount(customerDto);
        logger.info("Account created successfully");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ResponseDto(AccountConstant.STATUS_201, AccountConstant.MESSAGE_201));
    }

    @Operation(
            summary = "Get Operation",
            description = "Get Account  in SPY Bank"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Account of customer Get successfully"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal Server Error"
            )
    })
    @GetMapping("/fetch")
    public ResponseEntity<CustomerDto> fetchAccount(@RequestParam String mobileNumber) {
        logger.info("Fetch Account with mobile number: {}", mobileNumber);
        CustomerDto customerDto = accountServices.findAccount(mobileNumber);
        logger.info("Fetch Account successfully");
        return ResponseEntity.status(HttpStatus.OK).body(customerDto);
    }

    @Operation(
            summary = "Update Operation",
            description = "Update Account in SPY Bank"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Account of customer Updated successfully"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal Server Error",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponseDto.class
                            )
                    )
            )
    })
    @PutMapping("/update")
    public ResponseEntity<ResponseDto> updateAccount(@Valid @RequestBody CustomerDto customerDto) {
        logger.info("Update Account with mobile number: {}", customerDto.mobileNumber());
        boolean updated = accountServices.updateAccount(customerDto);
        if (updated) {
            logger.info("Account updated successfully");
            return ResponseEntity.status(HttpStatus.OK).body(new ResponseDto(AccountConstant.STATUS_200, AccountConstant.MESSAGE_200));
        }
        logger.info("Account update failed");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ResponseDto(AccountConstant.STATUS_417, AccountConstant.MESSAGE_417_UPDATE));
    }

    @Operation(
            summary = "Delete Operation",
            description = "Delete Account in SPY Bank"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Account of customer Deleted successfully"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal Server Error"
            )
    })
    @DeleteMapping("/delete")
    public ResponseEntity<ResponseDto> deleteAccount(@RequestParam String mobileNumber) {
        logger.info("Delete Account with mobile number: {}", mobileNumber);
        boolean deleted = accountServices.deleteAccount(mobileNumber);
        if (deleted) {
            logger.info("Account deleted successfully");
            return ResponseEntity.status(HttpStatus.OK).body(new ResponseDto(AccountConstant.STATUS_200, AccountConstant.MESSAGE_200));
        }
        logger.info("Account delete failed");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ResponseDto(AccountConstant.STATUS_417, AccountConstant.MESSAGE_417_DELETE));
    }

    @Operation(
            summary = "Build version",
            description = "get the Build version"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "get the Build version successfully"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal Server Error"
            )
    })
    @GetMapping("/build-info")
    public ResponseEntity<String> getBuildVersion() {
        logger.info("fetch Build version");    
        return ResponseEntity.status(HttpStatus.OK).body(buildInfo);
    }

    @Operation(
            summary = "Java version",
            description = "get the Java version"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "get the Java version successfully"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal Server Error"
            )
    })
    @Retry(name = "getJavaVersion", fallbackMethod = "getJavaVersionFallback")
    @GetMapping("/java-version")
    public ResponseEntity<String> getJavaVersion() {
        String javaVersion = environment.getProperty("JAVA_HOME");
        logger.info("get JavaVersion() method INVOKE");
        //throw new NullPointerException("Build info not available");
        return ResponseEntity.status(HttpStatus.OK).body(javaVersion);
    }

    public ResponseEntity<String> getJavaVersionFallback(Throwable throwable) {
        logger.info("getJavaVersionFallback() method INVOKE");
        return ResponseEntity.status(HttpStatus.OK).body("25.0 JDK");
    }



    @Operation(
            summary = "AccountDetails",
            description = "get the AccountDetails"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "get the AccountDetails successfully"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal Server Error"
            )
    })
    @GetMapping("/contact-info")
    public ResponseEntity<AccountContactInfoDTO> getAccountDetails() {
        logger.info("get AccountDetails method INVOKE");
        return ResponseEntity.status(HttpStatus.OK).body(accountContactInfoDTO);
    }
}
