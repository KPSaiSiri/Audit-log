package com.audit.auditframework.aspect;


import com.audit.auditframework.annotation.Auditable;
import com.audit.auditframework.entity.AuditLog;
import com.audit.auditframework.repository.AuditRepository;
import com.audit.auditframework.util.CorrelationIdUtil;
import com.audit.auditframework.util.TraceIdUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
// import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;


// import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Component;


import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import org.springframework.web.util.ContentCachingRequestWrapper;


import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;



@Aspect
@Component
public class AuditAspect {



    @Autowired
    private AuditRepository auditRepository;



   private final ObjectMapper objectMapper = new ObjectMapper();




    @Around(
            "execution(* com.audit.auditframework.controller..*(..)) " +
            "&& !execution(* com.audit.auditframework.controller.AuditController.*(..))"
    )
    public Object auditApi(
            ProceedingJoinPoint joinPoint
    ) throws Throwable {



        long startTime =
                System.currentTimeMillis();



        Object result = null;


        String status = "SUCCESS";


        String exceptionMessage = null;



        AuditLog auditLog =
                new AuditLog();



        try {


            result =
                    joinPoint.proceed();


        }
        catch(Exception e){


            status = "FAILED";


            exceptionMessage =
                    e.getMessage();


            throw e;

        }




        long executionTime =
                System.currentTimeMillis()
                        - startTime;




        /*
         Annotation Details
        */


        MethodSignature signature =
                (MethodSignature)
                        joinPoint.getSignature();



        Method method =
                signature.getMethod();



        Auditable auditable =
                method.getAnnotation(
                        Auditable.class
                );



        if(auditable != null){


            auditLog.setModule(
                    auditable.module()
            );


            auditLog.setAction(
                    auditable.action()
            );

        }





        /*
          API Information
        */


        auditLog.setApiName(
                joinPoint.getSignature()
                        .getName()
        );


        auditLog.setExecutionTime(
                executionTime
        );


        auditLog.setTimestamp(
                LocalDateTime.now()
        );


        auditLog.setStatus(
                status
        );


        auditLog.setExceptionMessage(
                exceptionMessage
        );






        ServletRequestAttributes attributes =
                (ServletRequestAttributes)
                        RequestContextHolder
                                .getRequestAttributes();




        if(attributes != null){


            HttpServletRequest request =
                    attributes.getRequest();



            HttpServletResponse response =
                    attributes.getResponse();




            /*
              Username
            */


            String username = null;



            Authentication authentication =
                    SecurityContextHolder
                            .getContext()
                            .getAuthentication();




            if(authentication != null
                    && authentication.isAuthenticated()
                    && !"anonymousUser".equals(
                    authentication.getPrincipal()
            )){


                username =
                        authentication.getName();

            }



            if(username == null){


                username =
                        request.getHeader(
                                "Username"
                        );

            }



            auditLog.setUsername(
                    username
            );






            /*
             Customer Id
            */


            auditLog.setCustomerId(
                    request.getHeader(
                            "Customer-Id"
                    )
            );






            /*
              Service Details
            */


            auditLog.setServiceName(
                    "UPI-SERVICE"
            );


            auditLog.setUri(
                    request.getRequestURI()
            );


            auditLog.setHttpMethod(
                    request.getMethod()
            );


            auditLog.setIpAddress(
                    request.getRemoteAddr()
            );


            auditLog.setUserAgent(
                    request.getHeader(
                            "User-Agent"
                    )
            );







            /*
              Correlation + Trace
            */


            auditLog.setCorrelationId(
                    CorrelationIdUtil
                            .getCorrelationId(request)
            );



            auditLog.setTraceId(
                    TraceIdUtil
                            .getTraceId(request)
            );







            /*
              HTTP Status
            */


            if(response != null){


                auditLog.setStatusCode(
                        response.getStatus()
                );

            }








            /*
              Request Body
            */


            ContentCachingRequestWrapper requestWrapper =
                    (ContentCachingRequestWrapper)
                            request.getAttribute(
                                    "REQUEST_WRAPPER"
                            );



            if(requestWrapper != null){


                String requestBody =
                        new String(
                                requestWrapper
                                        .getContentAsByteArray(),
                                StandardCharsets.UTF_8
                        );


                if(!requestBody.isBlank()){


                    auditLog.setRequestBody(
                            requestBody
                    );

                }

            }








            /*
              Response Body
              FIXED
            */


          /*
 Response Body
*/

if(result != null){


    try {


        Object responseObject = result;



        /*
         Extract ResponseEntity body
        */

        if(result instanceof ResponseEntity<?> responseEntity){


            responseObject =
                    responseEntity.getBody();

        }



        String responseBody =
                objectMapper.writeValueAsString(
                        responseObject
                );



        auditLog.setResponseBody(
                responseBody
        );


    }
    catch(Exception e){


        auditLog.setResponseBody(
                result.toString()
        );

    }

}


        }





        /*
          Save Audit
        */


        auditRepository.save(
                auditLog
        );




        return result;

    }

}