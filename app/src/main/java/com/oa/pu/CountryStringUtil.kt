package com.oa.pu

import java.util.HashMap
import java.util.Locale


class CountryStringUtil {

    companion object {


        var af_status = "";

        var AF_DATA: MutableMap<String,Any>? = HashMap();

        const val COUNTRY_Indonesia = "Indonesia"
        const val COUNTRY_VietNam = "VietNam"
        const val COUNTRY_ENGLISH = "English"
        const val message_check_update = "check update"
        const val message_network_error = "The network is disconnected, please check the network"
        const val message_reconnect = "reconnect"

        const val message_camera = "Camera"
        const val message_albumn = "Photo"
        const val message_file = "File"


        fun getString(channel_id: String, message: String): String {

            when (message) {
                message_check_update -> {
                    when (channel_id) {
                        "28" -> {
                            return "Periksa kemaskini"
                        }

                        "29" -> {
                            return "Periksa kemaskini"
                        }

                        "30" -> {
                            return "Kiểm tra cập nhật"
                        }

                        "33" -> {
                            return "Kiểm tra cập nhật"
                        }
                        "151"->{
                            return "Kiểm tra cập nhật"
                        }

                        "152"->{
                            return "Kiểm tra cập nhật"
                        }

                        "38" -> {
                            return "Kiểm tra cập nhật"
                        }

                        "32" -> {
                            return "verificar a actualização"
                        }

                        else -> {
                            return "check update"
                        }
                    }
                }

                message_network_error -> {
                    when (channel_id) {

                        "28" -> {
                            return "Jaringan  terputus, coba sambungkan kembali?"
                        }

                        "29" -> {
                            return "Jaringan  terputus, coba sambungkan kembali?"
                        }

                        "30" -> {
                            return "Mạng bị ngắt kết nối. Bạn có muốn cập nhật lại không?"
                        }

                        "33" -> {
                            return "Mạng bị ngắt kết nối. Bạn có muốn cập nhật lại không?"
                        }

                        "151" -> {
                            return "Mạng bị ngắt kết nối. Bạn có muốn cập nhật lại không?"
                        }

                        "152" -> {
                            return "Mạng bị ngắt kết nối. Bạn có muốn cập nhật lại không?"
                        }

                        "42" -> {
                            return "Mạng bị ngắt kết nối. Bạn có muốn cập nhật lại không?"
                        }


                        "38" -> {
                            return "Mạng bị ngắt kết nối. Bạn có muốn cập nhật lại không?"
                        }

                        "32" -> {
                            return "Desconectado, tente atualizar de novo?"
                        }

                        else -> {
                            return "Disconnected, try update again?"
                        }
                    }
                }


                message_reconnect -> {
                    when (channel_id) {

                        "28" -> {
                            return "Menghubungkan kembali"
                        }

                        "29" -> {
                            return "Menghubungkan kembali"
                        }

                        "30" -> {
                            return "kết nối lại"
                        }

                        "33" -> {
                            return "kết nối lại"
                        }

                        "151" -> {
                            return "kết nối lại"
                        }

                        "152" -> {
                            return "kết nối lại"
                        }

                        "42" -> {
                            return "kết nối lại"
                        }

                        "38" -> {
                            return "kết nối lại"
                        }

                        "32" -> {
                            return "Reconectar"
                        }

                        else -> {
                            return "Reconnect"
                        }
                    }
                }

                message_camera ->{
                    when(channel_id){
                        "28" -> {
                            return "Kamera"
                        }

                        "29" -> {
                            return "Kamera"
                        }

                        "30" -> {
                            return "Máy ảnh"
                        }

                        "33" -> {
                            return "Máy ảnh"
                        }

                        "151" -> {
                            return "Máy ảnh"
                        }

                        "152" -> {
                            return "Máy ảnh"
                        }

                        "42" -> {
                            return "Máy ảnh"
                        }

                        "38" -> {
                            return "Máy ảnh"
                        }

                        "32" -> {
                            return "Câmera"
                        }

                        else -> {
                            return "Camera"
                        }
                    }
                }

                message_albumn ->{
                    when(channel_id){
                        "28" -> {
                            return "Foto"
                        }

                        "29" -> {
                            return "Foto"
                        }

                        "30" -> {
                            return "Hình chụp"
                        }

                        "33" -> {
                            return "Hình chụp"
                        }

                        "151" -> {
                            return "Hình chụp"
                        }

                        "152" -> {
                            return "Hình chụp"
                        }


                        "42" -> {
                            return "Hình chụp"
                        }

                        "38" -> {
                            return "Hình chụp"
                        }

                        "32" -> {
                            return "Foto"
                        }

                        else -> {
                            return "Photo"
                        }
                    }
                }

                message_file ->{
                    when(channel_id){
                        "28" -> {
                            return "Folder"
                        }

                        "29" -> {
                            return "Folder"
                        }

                        "30" -> {
                            return "Tài liệu"
                        }

                        "33" -> {
                            return "Tài liệu"
                        }

                        "151" -> {
                            return "Tài liệu"
                        }

                        "152" -> {
                            return "Tài liệu"
                        }

                        "42" -> {
                            return "Tài liệu"
                        }

                        "38" -> {
                            return "Tài liệu"
                        }

                        "32" -> {
                            return "Arquivo"
                        }

                        else -> {
                            return "File"
                        }
                    }
                }

            }
            return message
        }

        fun getLang(country: String): String {
            when (country) {
                COUNTRY_Indonesia -> {
                    return "id";
                }

                COUNTRY_VietNam -> {
                    return "vi"
                }
            }

            return "en"
        }

        fun saveSuccess():String{

            var lang = Locale.getDefault().getLanguage().toLowerCase();
            Log.e("xxx", lang);

            when(lang){
                "id"->{
                    return "Disimpan berhasil";
                }

                "vi"->{
                    return "Lưu thành công";
                }

                else -> {
                    return "save success";
                }
            }
        }

    }


}