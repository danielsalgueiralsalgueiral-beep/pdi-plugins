package com.hitachivantara.hci.entity.hci;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonPropertyOrder({
        "NGA_Query_Id",
        "NGA_Status_Id",
        "NGA_Payload_Moved",
        "NGA_Substitute_Empty_Payload",
        "NGA_Doc_Name",
        "NGA_Payload_Archived",
        "HCI_id",
        "NGA_Metadata_Complete",
        "NGA_Payload_Pointer",
        "NGA_Record_GUID",
        "NGA_Migration_Package_Id",
        "NGA_Error_Backlog",
        "NGA_Classic_Archive_Id",
        "NGA_Archived_Payload_Pointer",
        "NGA_Metadata_Enriched",
        "NGA_Migration_Job_Id",
        "NGA_Payload_Annotated",
        "NGA_Data_Source_Id",
        "NGA_Record_Time",
        "NGA_Payload_Metadata",
        "NGA_Payload_Indexed",
        "NGA_Metadata_Exception"
})

public class Metadata {


    @JsonProperty("NGA_Query_Id")
    private List<String> nGAQueryId;
    @JsonProperty("NGA_Status_Id")
    private List<String> nGAStatusId;
    @JsonProperty("NGA_Payload_Moved")
    private List<String> nGAPayloadMoved;
    @JsonProperty("NGA_Substitute_Empty_Payload")
    private List<String> nGASubstituteEmptyPayload;
    @JsonProperty("NGA_Doc_Name")
    private List<String> nGADocName;
    @JsonProperty("NGA_Payload_Archived")
    private List<String> nGAPayloadArchived;
    @JsonProperty("HCI_id")
    private List<String> hCIId;
    @JsonProperty("NGA_Metadata_Complete")
    private List<String> nGAMetadataComplete;
    @JsonProperty("NGA_Payload_Pointer")
    private List<String> nGAPayloadPointer;
    @JsonProperty("NGA_Record_GUID")
    private List<String> nGARecordGUID;
    @JsonProperty("NGA_Migration_Package_Id")
    private List<String> nGAMigrationPackageId;
    @JsonProperty("NGA_Error_Backlog")
    private List<String> nGAErrorBacklog;
    @JsonProperty("NGA_Classic_Archive_Id")
    private List<String> nGAClassicArchiveId;
    @JsonProperty("NGA_Archived_Payload_Pointer")
    private List<String> nGAArchivedPayloadPointer;
    @JsonProperty("NGA_Metadata_Enriched")
    private List<String> nGAMetadataEnriched;
    @JsonProperty("NGA_Migration_Job_Id")
    private List<String> nGAMigrationJobId;
    @JsonProperty("NGA_Payload_Annotated")
    private List<String> nGAPayloadAnnotated;
    @JsonProperty("NGA_Data_Source_Id")
    private List<String> nGADataSourceId;
    @JsonProperty("NGA_Record_Time")
    private List<String> nGARecordTime;
    @JsonProperty("NGA_Payload_Metadata")
    private List<String> nGAPayloadMetadata;
    @JsonProperty("NGA_Payload_Indexed")
    private List<String> nGAPayloadIndexed;
    @JsonProperty("NGA_Metadata_Exception")
    private List<String> nGAMetadataException;

    @JsonProperty("NGA_Query_Id")
    public List<String> getNGAQueryId() {
        return nGAQueryId;
    }

    @JsonProperty("NGA_Query_Id")
    public void setNGAQueryId(List<String> nGAQueryId) {
        this.nGAQueryId = nGAQueryId;
    }

    @JsonProperty("NGA_Status_Id")
    public List<String> getNGAStatusId() {
        return nGAStatusId;
    }

    @JsonProperty("NGA_Status_Id")
    public void setNGAStatusId(List<String> nGAStatusId) {
        this.nGAStatusId = nGAStatusId;
    }

    @JsonProperty("NGA_Payload_Moved")
    public List<String> getNGAPayloadMoved() {
        return nGAPayloadMoved;
    }

    @JsonProperty("NGA_Payload_Moved")
    public void setNGAPayloadMoved(List<String> nGAPayloadMoved) {
        this.nGAPayloadMoved = nGAPayloadMoved;
    }

    @JsonProperty("NGA_Substitute_Empty_Payload")
    public List<String> getNGASubstituteEmptyPayload() {
        return nGASubstituteEmptyPayload;
    }

    @JsonProperty("NGA_Substitute_Empty_Payload")
    public void setNGASubstituteEmptyPayload(List<String> nGASubstituteEmptyPayload) {
        this.nGASubstituteEmptyPayload = nGASubstituteEmptyPayload;
    }

    @JsonProperty("NGA_Doc_Name")
    public List<String> getNGADocName() {
        return nGADocName;
    }

    @JsonProperty("NGA_Doc_Name")
    public void setNGADocName(List<String> nGADocName) {
        this.nGADocName = nGADocName;
    }

    @JsonProperty("NGA_Payload_Archived")
    public List<String> getNGAPayloadArchived() {
        return nGAPayloadArchived;
    }

    @JsonProperty("NGA_Payload_Archived")
    public void setNGAPayloadArchived(List<String> nGAPayloadArchived) {
        this.nGAPayloadArchived = nGAPayloadArchived;
    }

    @JsonProperty("HCI_id")
    public List<String> getHCIId() {
        return hCIId;
    }

    @JsonProperty("HCI_id")
    public void setHCIId(List<String> hCIId) {
        this.hCIId = hCIId;
    }

    @JsonProperty("NGA_Metadata_Complete")
    public List<String> getNGAMetadataComplete() {
        return nGAMetadataComplete;
    }

    @JsonProperty("NGA_Metadata_Complete")
    public void setNGAMetadataComplete(List<String> nGAMetadataComplete) {
        this.nGAMetadataComplete = nGAMetadataComplete;
    }

    @JsonProperty("NGA_Payload_Pointer")
    public List<String> getNGAPayloadPointer() {
        return nGAPayloadPointer;
    }

    @JsonProperty("NGA_Payload_Pointer")
    public void setNGAPayloadPointer(List<String> nGAPayloadPointer) {
        this.nGAPayloadPointer = nGAPayloadPointer;
    }

    @JsonProperty("NGA_Record_GUID")
    public List<String> getNGARecordGUID() {
        return nGARecordGUID;
    }

    @JsonProperty("NGA_Record_GUID")
    public void setNGARecordGUID(List<String> nGARecordGUID) {
        this.nGARecordGUID = nGARecordGUID;
    }

    @JsonProperty("NGA_Migration_Package_Id")
    public List<String> getNGAMigrationPackageId() {
        return nGAMigrationPackageId;
    }

    @JsonProperty("NGA_Migration_Package_Id")
    public void setNGAMigrationPackageId(List<String> nGAMigrationPackageId) {
        this.nGAMigrationPackageId = nGAMigrationPackageId;
    }

    @JsonProperty("NGA_Error_Backlog")
    public List<String> getNGAErrorBacklog() {
        return nGAErrorBacklog;
    }

    @JsonProperty("NGA_Error_Backlog")
    public void setNGAErrorBacklog(List<String> nGAErrorBacklog) {
        this.nGAErrorBacklog = nGAErrorBacklog;
    }

    @JsonProperty("NGA_Classic_Archive_Id")
    public List<String> getNGAClassicArchiveId() {
        return nGAClassicArchiveId;
    }

    @JsonProperty("NGA_Classic_Archive_Id")
    public void setNGAClassicArchiveId(List<String> nGAClassicArchiveId) {
        this.nGAClassicArchiveId = nGAClassicArchiveId;
    }

    @JsonProperty("NGA_Archived_Payload_Pointer")
    public List<String> getNGAArchivedPayloadPointer() {
        return nGAArchivedPayloadPointer;
    }

    @JsonProperty("NGA_Archived_Payload_Pointer")
    public void setNGAArchivedPayloadPointer(List<String> nGAArchivedPayloadPointer) {
        this.nGAArchivedPayloadPointer = nGAArchivedPayloadPointer;
    }

    @JsonProperty("NGA_Metadata_Enriched")
    public List<String> getNGAMetadataEnriched() {
        return nGAMetadataEnriched;
    }

    @JsonProperty("NGA_Metadata_Enriched")
    public void setNGAMetadataEnriched(List<String> nGAMetadataEnriched) {
        this.nGAMetadataEnriched = nGAMetadataEnriched;
    }

    @JsonProperty("NGA_Migration_Job_Id")
    public List<String> getNGAMigrationJobId() {
        return nGAMigrationJobId;
    }

    @JsonProperty("NGA_Migration_Job_Id")
    public void setNGAMigrationJobId(List<String> nGAMigrationJobId) {
        this.nGAMigrationJobId = nGAMigrationJobId;
    }

    @JsonProperty("NGA_Payload_Annotated")
    public List<String> getNGAPayloadAnnotated() {
        return nGAPayloadAnnotated;
    }

    @JsonProperty("NGA_Payload_Annotated")
    public void setNGAPayloadAnnotated(List<String> nGAPayloadAnnotated) {
        this.nGAPayloadAnnotated = nGAPayloadAnnotated;
    }

    @JsonProperty("NGA_Data_Source_Id")
    public List<String> getNGADataSourceId() {
        return nGADataSourceId;
    }

    @JsonProperty("NGA_Data_Source_Id")
    public void setNGADataSourceId(List<String> nGADataSourceId) {
        this.nGADataSourceId = nGADataSourceId;
    }

    @JsonProperty("NGA_Record_Time")
    public List<String> getNGARecordTime() {
        return nGARecordTime;
    }

    @JsonProperty("NGA_Record_Time")
    public void setNGARecordTime(List<String> nGARecordTime) {
        this.nGARecordTime = nGARecordTime;
    }

    @JsonProperty("NGA_Payload_Metadata")
    public List<String> getNGAPayloadMetadata() {
        return nGAPayloadMetadata;
    }

    @JsonProperty("NGA_Payload_Metadata")
    public void setNGAPayloadMetadata(List<String> nGAPayloadMetadata) {
        this.nGAPayloadMetadata = nGAPayloadMetadata;
    }

    @JsonProperty("NGA_Payload_Indexed")
    public List<String> getNGAPayloadIndexed() {
        return nGAPayloadIndexed;
    }

    @JsonProperty("NGA_Payload_Indexed")
    public void setNGAPayloadIndexed(List<String> nGAPayloadIndexed) {
        this.nGAPayloadIndexed = nGAPayloadIndexed;
    }

    @JsonProperty("NGA_Metadata_Exception")
    public List<String> getNGAMetadataException() {
        return nGAMetadataException;
    }

    @JsonProperty("NGA_Metadata_Exception")
    public void setNGAMetadataException(List<String> nGAMetadataException) {
        this.nGAMetadataException = nGAMetadataException;
    }
}
