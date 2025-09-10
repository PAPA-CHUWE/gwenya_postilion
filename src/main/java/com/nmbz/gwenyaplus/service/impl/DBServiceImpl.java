//package com.nmbz.gwenyaplus.service.impl;
//
///**
// * Created by IntelliJ IDEA.
// * User: arnoldm
// * Email: arnoldmanyere@gmail.com
// * Phone: +263 779 056 314
// * Date: 12/8/22
// * Time: 11:36 AM
// */
//import com.nmbz.gwenyaplus.pojo.NMBApiResponse;
//import com.nmbz.gwenyaplus.pojo.NMBZApiRequest;
//import com.nmbz.gwenyaplus.service.DBService;
//import com.nmbz.gwenyaplus.service.LoggingService;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import javax.persistence.EntityManager;
//import javax.persistence.ParameterMode;
//import javax.persistence.PersistenceException;
//import javax.persistence.StoredProcedureQuery;
//import org.apache.commons.lang3.StringUtils;
//import org.apache.commons.lang3.exception.ExceptionUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import postilion.realtime.sdk.util.DateTime;
//
//@Service
//public class DBServiceImpl implements DBService {
//    @Autowired
//    private EntityManager em;
//
//    @Autowired
//    private LoggingService loggingService;
//
//    public NMBApiResponse getCards(NMBZApiRequest request) {
//        this.loggingService.log("REQUEST", "SUCCESS", "Get Cards", request.toString());
//        String accountNumber = StringUtils.right("00000000000000" + request.getRequestBody().get("accountNumber").toString().trim(), 13);
//        List<Map> cards = new ArrayList<>();
//        try {
//            String Query = "SELECT DISTINCT a.pan as Card_Number, a.Account_id,d.Expiry_date,card_status FROM [postcard].[dbo].[pc_card_accounts_1_A] A join pc_cards_1_A D ON D.pan = a.pan where a.account_id='" + accountNumber + "' and hold_rsp_code is null and card_status='1'";
//            List<Object[]> list = this.em.createNativeQuery(Query).getResultList();
//            int id = 0;
//            for (Object[] q1 : list) {
//                try {
//                    Map<Object, Object> card = new HashMap<>();
//                    card.put("id", Integer.valueOf(id++));
//                    card.put("cardNumber", q1[0].toString().trim());
//                    cards.add(card);
//                } catch (NullPointerException nullPointerException) {}
//            }
//            if (cards.size() < 1) {
//                Map<Object, Object> map = new HashMap<>();
//                map.put("reason", cards);
//                this.loggingService.log("RESPONSE", "SUCCESS", "Get Cards", "No Cards Found.");
//                return new NMBApiResponse("200", "NONE", map);
//            }
//            Map<Object, Object> response = new HashMap<>();
//            response.put("cards", cards);
//            this.loggingService.log("RESPONSE", "SUCCESS", "Get Cards", response.toString());
//            return new NMBApiResponse("200", "SUCCESS", response);
//        } catch (Exception e) {
//            e.printStackTrace();
//            Map<Object, Object> reason = new HashMap<>();
//            reason.put("reason", "Failed to get Cards for this account.");
//            this.loggingService.log("RESPONSE", "SUCCESS", "Get Cards", reason.toString());
//            return new NMBApiResponse("200", "FAILED", reason);
//        }
//    }
//
//    public NMBApiResponse getAccount(NMBZApiRequest request) {
//        this.loggingService.log("REQUEST", "SUCCESS", "Get Accounts", request.toString());
//        String cardNumber = request.getRequestBody().get("cardNumber").toString().trim();
//        List<Map> accounts = new ArrayList<>();
//        try {
//            String Query = "SELECT DISTINCT a.pan as Card_Number, a.Account_id,d.Expiry_date,card_status,a.last_updated_date FROM [postcard].[dbo].[pc_card_accounts_1_A] A join pc_cards_1_A D ON D.pan = a.pan where a.pan='" + cardNumber + "' and a.account_id not like '0000000%' and hold_rsp_code is null and card_status='1'";
//            List<Object[]> list = this.em.createNativeQuery(Query).getResultList();
//            int id = 0;
//            for (Object[] q1 : list) {
//                try {
//                    Map<Object, Object> account = new HashMap<>();
//                    account.put("id", Integer.valueOf(id++));
//                    account.put("accountNumber", q1[1].toString().trim());
//                    accounts.add(account);
//                } catch (NullPointerException nullPointerException) {}
//            }
//            Map<Object, Object> response = new HashMap<>();
//            response.put("accounts", accounts);
//            this.loggingService.log("RESPONSE", "SUCCESS", "Get Accounts", response.toString());
//            return new NMBApiResponse("200", "SUCCESS", response);
//        } catch (Exception e) {
//            e.printStackTrace();
//            Map<Object, Object> reason = new HashMap<>();
//            reason.put("reason", "Failed to get Account for this card.");
//            this.loggingService.log("RESPONSE", "FAILED", "Get Accounts", reason.toString());
//            return new NMBApiResponse("200", "FAILED", reason);
//        }
//    }
//
//    @Transactional
//    public NMBApiResponse linkCard(NMBZApiRequest request) {
//        try {
//            String user, pan = request.getRequestBody().get("cardNumber").toString();
//            String category = request.getRequestBody().get("category").toString();
//            String customer = request.getRequestBody().get("customer").toString();
//            String account = request.getRequestBody().get("accountNumber").toString();
//            String cardProgram = request.getRequestBody().get("card_program").toString();
//            String expiryDate = request.getRequestBody().get("expiryDate").toString();
//            try {
//                user = request.getRequestBody().get("user").toString().split("@")[0];
//            } catch (NullPointerException ex) {
//                user = "SYSTEM";
//            } catch (ArrayIndexOutOfBoundsException ex) {
//                user = request.getRequestBody().get("user").toString();
//            }
//            String accountType = "20";
//            if (category.equalsIgnoreCase("1707"))
//                accountType = "10";
//            StoredProcedureQuery query = this.em.createStoredProcedureQuery("cm_update_card_account")
//                    .registerStoredProcedureParameter("issuer_nr", Integer.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("pan", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("seq_nr", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("account_id", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("account_type_nominated", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("account_type_qualifier", Integer.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("last_updated", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("last_user", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("account_type", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("customer_id", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("account_nickname", String.class, ParameterMode.IN)
//                    .setParameter("issuer_nr", Integer.valueOf(1))
//                    .setParameter("pan", pan)
//                    .setParameter("seq_nr", "001")
//                    .setParameter("account_id", account)
//                    .setParameter("account_type_nominated", accountType)
//                    .setParameter("account_type_qualifier", Integer.valueOf(1))
//                    .setParameter("last_updated", (new DateTime()).get("yyyy-MM-dd HH:mm:ss.SSS"))
//                    .setParameter("last_user", user).setParameter("account_type", accountType)
//                    .setParameter("customer_id", customer).setParameter("account_nickname", "");
//
//            query.executeUpdate();
//            query = this.em.createStoredProcedureQuery("cm_upd_card")
//                    .registerStoredProcedureParameter("issuer_nr", Integer.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("pan", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("seq_nr", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("card_program", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("default_account_type", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("card_status", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("expiry_date", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("hold_rsp_code", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("track2_value", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("track2_value_offset", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("pvki_or_pin_length", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("pvki2_or_pin2_length", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("pvv_or_pin_offset", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("pvv2_or_pin2_offset", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("validation_data_question", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("validation_data", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("cardholder_rsp_info", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("mailer_destination", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("discretionary_data", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("date_issued", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("date_activated", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("issuer_reference", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("last_updated", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("last_user", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("last_user_domain_name", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("card_custom_state", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("branch_code", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("customer_id", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("batch_nr", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("company_card", Integer.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("reset_pin_try_cnt_secure", Integer.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("reset_pin_try_cnt_insecure", Integer.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("extended_fields", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("dcvv_key_index", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("contactless_disc_data", String.class, ParameterMode.IN)
//                    .setParameter("issuer_nr", Integer.valueOf(1))
//                    .setParameter("pan", pan)
//                    .setParameter("seq_nr", "001")
//                    .setParameter("card_program", cardProgram)
//                    .setParameter("default_account_type", accountType)
//                    .setParameter("card_status", "1")
//                    .setParameter("expiry_date", expiryDate)
//                    .setParameter("hold_rsp_code", "")
//                    .setParameter("track2_value", "")
//                    .setParameter("track2_value_offset", "")
//                    .setParameter("pvki_or_pin_length", "4")
//                    .setParameter("pvki2_or_pin2_length", "")
//                    .setParameter("pvv_or_pin_offset", "")
//                    .setParameter("pvv2_or_pin2_offset", "")
//                    .setParameter("validation_data_question", "")
//                    .setParameter("validation_data", "")
//                    .setParameter("cardholder_rsp_info", "1")
//                    .setParameter("mailer_destination", "0")
//                    .setParameter("discretionary_data", "")
//                    .setParameter("date_issued", "")
//                    .setParameter("date_activated", (new DateTime()).get("yyyy-MM-dd HH:mm:ss.SSS"))
//                    .setParameter("issuer_reference", "")
//                    .setParameter("last_updated", (new DateTime()).get("yyyy-MM-dd HH:mm:ss.SSS"))
//                    .setParameter("last_user", user)
//                    .setParameter("last_user_domain_name", user)
//                    .setParameter("card_custom_state", "")
//                    .setParameter("branch_code", "")
//                    .setParameter("customer_id", customer)
//                    .setParameter("batch_nr", "")
//                    .setParameter("company_card", Integer.valueOf(0))
//                    .setParameter("reset_pin_try_cnt_secure", Integer.valueOf(0))
//                    .setParameter("reset_pin_try_cnt_insecure", Integer.valueOf(0))
//                    .setParameter("extended_fields", "")
//                    .setParameter("dcvv_key_index", "")
//                    .setParameter("contactless_disc_data", "");
//            query.execute();
//            Map<Object, Object> response = new HashMap<>();
//            response.put("reason", "Card issued : *********" + pan.substring(pan.length() - 4));
//            this.loggingService.log("SUCCESS", "RESPONSE", "Issue Card", response.toString());
//            return new NMBApiResponse("200", "SUCCESS", response);
//        } catch (PersistenceException ex) {
//            ex.printStackTrace();
//            this.loggingService.log("EXCEPTION", "PROCESS", "Issue Card", ExceptionUtils.getStackTrace((Throwable)ex));
//            Map<Object, Object> response = new HashMap<>();
//            response.put("reason", "Card does not exist. Cannot update non-existent card");
//            this.loggingService.log("FAILED", "RESPONSE", "Issue Card", response.toString());
//            return new NMBApiResponse("200", "FAILED", response);
//        } catch (Exception exx) {
//            exx.printStackTrace();
//            this.loggingService.log("EXCEPTION", "PROCESS", "Issue Card", ExceptionUtils.getStackTrace(exx));
//            Map<Object, Object> response = new HashMap<>();
//            response.put("reason", "Failed to Issue this card.");
//            this.loggingService.log("FAILED", "RESPONSE", "Issue Card", response.toString());
//            return new NMBApiResponse("200", "FAILED", response);
//        }
//    }
//
//    @Transactional
//    public NMBApiResponse linkCardNostro(NMBZApiRequest request) {
//        try {
//            String user, pan = request.getRequestBody().get("cardNumber").toString();
//            String category = request.getRequestBody().get("category").toString();
//            String customer = request.getRequestBody().get("customer").toString();
//            String account = request.getRequestBody().get("accountNumber").toString();
//            String cardProgram = request.getRequestBody().get("card_program").toString();
//            String expiryDate = request.getRequestBody().get("expiryDate").toString();
//            try {
//                user = request.getRequestBody().get("user").toString().split("@")[0];
//            } catch (NullPointerException ex) {
//                user = "SYSTEM";
//            } catch (ArrayIndexOutOfBoundsException ex) {
//                user = request.getRequestBody().get("user").toString();
//            }
//            String accountType = "20";
//            if (category.equalsIgnoreCase("1707"))
//                accountType = "10";
//            StoredProcedureQuery query = this.em.createStoredProcedureQuery("cm_update_card_account")
//                    .registerStoredProcedureParameter("issuer_nr", Integer.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("pan", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("seq_nr", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("account_id", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("account_type_nominated", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("account_type_qualifier", Integer.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("last_updated", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("last_user", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("account_type", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("customer_id", String.class, ParameterMode.IN)
//                    .registerStoredProcedureParameter("account_nickname", String.class, ParameterMode.IN)
//                    .setParameter("issuer_nr", Integer.valueOf(1))
//                    .setParameter("pan", pan)
//                    .setParameter("seq_nr", "001")
//                    .setParameter("account_id", account)
//                    .setParameter("account_type_nominated", accountType)
//                    .setParameter("account_type_qualifier", Integer.valueOf(1))
//                    .setParameter("last_updated", (new DateTime()).get("yyyy-MM-dd HH:mm:ss.SSS"))
//                    .setParameter("last_user", user).setParameter("account_type", accountType)
//                    .setParameter("customer_id", customer).setParameter("account_nickname", "");
//
//            query.executeUpdate();
//            query = this.em.createStoredProcedureQuery("cm_upd_card").registerStoredProcedureParameter("issuer_nr", Integer.class, ParameterMode.IN).registerStoredProcedureParameter("pan", String.class, ParameterMode.IN).registerStoredProcedureParameter("seq_nr", String.class, ParameterMode.IN).registerStoredProcedureParameter("card_program", String.class, ParameterMode.IN).registerStoredProcedureParameter("default_account_type", String.class, ParameterMode.IN).registerStoredProcedureParameter("card_status", String.class, ParameterMode.IN).registerStoredProcedureParameter("expiry_date", String.class, ParameterMode.IN).registerStoredProcedureParameter("hold_rsp_code", String.class, ParameterMode.IN).registerStoredProcedureParameter("track2_value", String.class, ParameterMode.IN).registerStoredProcedureParameter("track2_value_offset", String.class, ParameterMode.IN).registerStoredProcedureParameter("pvki_or_pin_length", String.class, ParameterMode.IN).registerStoredProcedureParameter("pvki2_or_pin2_length", String.class, ParameterMode.IN).registerStoredProcedureParameter("pvv_or_pin_offset", String.class, ParameterMode.IN).registerStoredProcedureParameter("pvv2_or_pin2_offset", String.class, ParameterMode.IN).registerStoredProcedureParameter("validation_data_question", String.class, ParameterMode.IN).registerStoredProcedureParameter("validation_data", String.class, ParameterMode.IN).registerStoredProcedureParameter("cardholder_rsp_info", String.class, ParameterMode.IN).registerStoredProcedureParameter("mailer_destination", String.class, ParameterMode.IN).registerStoredProcedureParameter("discretionary_data", String.class, ParameterMode.IN).registerStoredProcedureParameter("date_issued", String.class, ParameterMode.IN).registerStoredProcedureParameter("date_activated", String.class, ParameterMode.IN).registerStoredProcedureParameter("issuer_reference", String.class, ParameterMode.IN).registerStoredProcedureParameter("last_updated", String.class, ParameterMode.IN).registerStoredProcedureParameter("last_user", String.class, ParameterMode.IN).registerStoredProcedureParameter("last_user_domain_name", String.class, ParameterMode.IN).registerStoredProcedureParameter("card_custom_state", String.class, ParameterMode.IN).registerStoredProcedureParameter("branch_code", String.class, ParameterMode.IN).registerStoredProcedureParameter("customer_id", String.class, ParameterMode.IN).registerStoredProcedureParameter("batch_nr", String.class, ParameterMode.IN).registerStoredProcedureParameter("company_card", Integer.class, ParameterMode.IN).registerStoredProcedureParameter("reset_pin_try_cnt_secure", Integer.class, ParameterMode.IN).registerStoredProcedureParameter("reset_pin_try_cnt_insecure", Integer.class, ParameterMode.IN).registerStoredProcedureParameter("extended_fields", String.class, ParameterMode.IN).registerStoredProcedureParameter("dcvv_key_index", String.class, ParameterMode.IN).registerStoredProcedureParameter("contactless_disc_data", String.class, ParameterMode.IN).setParameter("issuer_nr", Integer.valueOf(1)).setParameter("pan", pan).setParameter("seq_nr", "001").setParameter("card_program", cardProgram).setParameter("default_account_type", accountType).setParameter("card_status", "1").setParameter("expiry_date", expiryDate).setParameter("hold_rsp_code", "").setParameter("track2_value", "").setParameter("track2_value_offset", "").setParameter("pvki_or_pin_length", "4").setParameter("pvki2_or_pin2_length", "").setParameter("pvv_or_pin_offset", "").setParameter("pvv2_or_pin2_offset", "").setParameter("validation_data_question", "").setParameter("validation_data", "").setParameter("cardholder_rsp_info", "1").setParameter("mailer_destination", "0").setParameter("discretionary_data", "").setParameter("date_issued", "").setParameter("date_activated", (new DateTime()).get("yyyy-MM-dd HH:mm:ss.SSS")).setParameter("issuer_reference", "").setParameter("last_updated", (new DateTime()).get("yyyy-MM-dd HH:mm:ss.SSS")).setParameter("last_user", user).setParameter("last_user_domain_name", user).setParameter("card_custom_state", "").setParameter("branch_code", "").setParameter("customer_id", customer).setParameter("batch_nr", "").setParameter("company_card", Integer.valueOf(0)).setParameter("reset_pin_try_cnt_secure", Integer.valueOf(0)).setParameter("reset_pin_try_cnt_insecure", Integer.valueOf(0)).setParameter("extended_fields", "").setParameter("dcvv_key_index", "").setParameter("contactless_disc_data", "");
//            query.execute();
//            Map<Object, Object> response = new HashMap<>();
//            response.put("reason", "Card issued : *********" + pan.substring(pan.length() - 4));
//            this.loggingService.log("SUCCESS", "RESPONSE", "Issue Card", response.toString());
//            return new NMBApiResponse("200", "SUCCESS", response);
//        } catch (PersistenceException ex) {
//            ex.printStackTrace();
//            this.loggingService.log("EXCEPTION", "PROCESS", "Issue Card", ExceptionUtils.getStackTrace((Throwable)ex));
//            Map<Object, Object> response = new HashMap<>();
//            response.put("reason", "Card does not exist. Cannot update non-existent card");
//            this.loggingService.log("FAILED", "RESPONSE", "Issue Card", response.toString());
//            return new NMBApiResponse("200", "FAILED", response);
//        } catch (Exception exx) {
//            exx.printStackTrace();
//            this.loggingService.log("EXCEPTION", "PROCESS", "Issue Card", ExceptionUtils.getStackTrace(exx));
//            Map<Object, Object> response = new HashMap<>();
//            response.put("reason", "Failed to Issue this card.");
//            this.loggingService.log("FAILED", "RESPONSE", "Issue Card", response.toString());
//            return new NMBApiResponse("200", "FAILED", response);
//        }
//    }
//
//    @Transactional
//    public NMBApiResponse deLinkCard(NMBZApiRequest request) {
//        try {
//            String pan = request.getRequestBody().get("cardNumber").toString();
//            String category = request.getRequestBody().get("category").toString();
//            String account = request.getRequestBody().get("accountNumber").toString();
//            String accountType = "20";
//            if (category.equalsIgnoreCase("1707"))
//                accountType = "10";
//            StoredProcedureQuery query = this.em.createStoredProcedureQuery("cm_del_card_acc").registerStoredProcedureParameter("issuer_nr", Integer.class, ParameterMode.IN).registerStoredProcedureParameter("pan", String.class, ParameterMode.IN).registerStoredProcedureParameter("seq_nr", String.class, ParameterMode.IN).registerStoredProcedureParameter("account_id", String.class, ParameterMode.IN).registerStoredProcedureParameter("account_type_nominated", String.class, ParameterMode.IN).registerStoredProcedureParameter("account_type", String.class, ParameterMode.IN).setParameter("issuer_nr", Integer.valueOf(1)).setParameter("pan", pan).setParameter("seq_nr", "001").setParameter("account_id", account).setParameter("account_type_nominated", accountType).setParameter("account_type", accountType);
//            query.executeUpdate();
//            Map<Object, Object> response = new HashMap<>();
//            response.put("reason", "Card Delinking Success : *********" + pan.substring(pan.length() - 4));
//            this.loggingService.log("SUCCESS", "RESPONSE", "Delink Card", response.toString());
//            return new NMBApiResponse("200", "SUCCESS", response);
//        } catch (PersistenceException ex) {
//            this.loggingService.log("EXCEPTION", "PROCESS", "Delink Card", ExceptionUtils.getStackTrace((Throwable)ex));
//            Map<Object, Object> response = new HashMap<>();
//            response.put("reason", "Card does not exist. Cannot update non-existent card");
//            this.loggingService.log("FAILED", "RESPONSE", "Delink Card", response.toString());
//            return new NMBApiResponse("200", "FAILED", response);
//        } catch (Exception exx) {
//            this.loggingService.log("EXCEPTION", "PROCESS", "Delink Card", ExceptionUtils.getStackTrace(exx));
//            Map<Object, Object> response = new HashMap<>();
//            response.put("reason", "Failed to Delink this card.");
//            this.loggingService.log("FAILED", "RESPONSE", "Delink Card", response.toString());
//            return new NMBApiResponse("200", "FAILED", response);
//        }
//    }
//}
//
